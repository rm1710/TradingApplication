
package com.trading.service.serviceImpl;

import static com.trading.enums.OrderStatus.PENDING;
import static com.trading.enums.OrderStatus.SUCCESS;
import static com.trading.enums.OrderType.BUY;
import static com.trading.enums.OrderType.SELL;
import static java.math.BigDecimal.ZERO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trading.entity.AssetEntity;
import com.trading.entity.CoinEntity;
import com.trading.entity.OrderEntity;
import com.trading.entity.OrderItemEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.OrderType;
import com.trading.repository.OrderItemRepository;
import com.trading.repository.OrderRepository;
import com.trading.service.AssetService;
import com.trading.service.OrderService;
import com.trading.service.WalletService;

@Service
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final WalletService walletService;
	private final AssetService assetService;

	public OrderServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			WalletService walletService, AssetService assetService) {

		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.walletService = walletService;
		this.assetService = assetService;
	}

	@Override
	public OrderEntity createOrder(UserEntity user, OrderItemEntity orderItem, OrderType orderType) {

		BigDecimal price = orderItem.getCoin().getCurrentPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));

		OrderEntity order = new OrderEntity();

		order.setUser(user);
		order.setOrderItem(orderItem);
		order.setOrderType(orderType);
		order.setPrice(price);
		order.setTimeStamp(LocalDateTime.now());
		order.setStatus(PENDING);

		return orderRepository.save(order);
	}

	@Override
	public OrderEntity getOrderById(Long orderId) throws Exception {

		return orderRepository.findById(orderId).orElseThrow(() -> new Exception("Order not found"));
	}

	@Override
	public List<OrderEntity> getAllOrdersOfUser(Long userId, OrderType orderType, String assetSymbol) {

		return orderRepository.findByUserId(userId);
	}

	@Override
	public OrderItemEntity createOrderItem(CoinEntity coin, double quantity, BigDecimal buyPrice,
			BigDecimal sellPrice) {

		OrderItemEntity orderItem = new OrderItemEntity();

		orderItem.setCoin(coin);
		orderItem.setQuantity(quantity);
		orderItem.setBuyPrice(buyPrice);
		orderItem.setSellPrice(sellPrice);

		return orderItemRepository.save(orderItem);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public OrderEntity buyAsset(CoinEntity coin, double quantity, UserEntity user) throws Exception {

		validateQuantity(quantity);

		Objects.requireNonNull(coin, "Coin must not be null");
		Objects.requireNonNull(user, "User must not be null");

		BigDecimal buyPrice = coin.getCurrentPrice();

		OrderItemEntity orderItem = createOrderItem(coin, quantity, buyPrice, ZERO);

		OrderEntity order = createOrder(user, orderItem, BUY);

		orderItem.setOrder(order);
		orderItemRepository.save(orderItem);

		walletService.payOrderPayment(order, user);

		AssetEntity existingAsset = assetService.findAssetByUserIdAndCoinId(user.getId(), coin.getId());

		if (existingAsset == null) {
			assetService.createAsset(user, coin, quantity);
		} else {
			assetService.updateAsset(existingAsset.getId(), quantity);
		}

		order.setStatus(SUCCESS);

		return orderRepository.save(order);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public OrderEntity sellAsset(CoinEntity coin, double quantity, UserEntity user) throws Exception {

		validateQuantity(quantity);

		Objects.requireNonNull(coin, "Coin must not be null");
		Objects.requireNonNull(user, "User must not be null");

		AssetEntity asset = assetService.findAssetByUserIdAndCoinId(user.getId(), coin.getId());

		if (asset == null) {
			throw new Exception("Asset not found");
		}

		if (asset.getQuantity() < quantity) {
			throw new Exception("Insufficient quantity to sell");
		}

		BigDecimal buyPrice = asset.getBuyPrice();
		BigDecimal sellPrice = coin.getCurrentPrice();

		OrderItemEntity orderItem = createOrderItem(coin, quantity, buyPrice, sellPrice);

		OrderEntity order = createOrder(user, orderItem, SELL);

		orderItem.setOrder(order);
		orderItemRepository.save(orderItem);

		walletService.payOrderPayment(order, user);

		AssetEntity updatedAsset = assetService.updateAsset(asset.getId(), -quantity);

		if (updatedAsset.getQuantity() <= 0) {
			assetService.deleteAsset(updatedAsset.getId());
		}

		order.setStatus(SUCCESS);

		return orderRepository.save(order);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public OrderEntity processOrder(CoinEntity coin, double quantity, OrderType orderType, UserEntity user)
			throws Exception {

		Objects.requireNonNull(orderType, "Order type must not be null");

		if (orderType == BUY) {
			return buyAsset(coin, quantity, user);
		}

		if (orderType == SELL) {
			return sellAsset(coin, quantity, user);
		}

		throw new IllegalArgumentException("Invalid order type");
	}

	private void validateQuantity(double quantity) {
		if (!Double.isFinite(quantity) || quantity <= 0) {
			throw new IllegalArgumentException("Quantity must be greater than zero");
		}
	}
}
