package com.trading.service.serviceImpl;

import static com.trading.enums.OrderStatus.PENDING;
import static com.trading.enums.OrderStatus.SUCCESS;
import static com.trading.enums.OrderType.BUY;
import static com.trading.enums.OrderType.SELL;
import static java.math.BigDecimal.ZERO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.trading.entity.CoinEntity;
import com.trading.entity.OrderEntity;
import com.trading.entity.OrderItemEntity;
import com.trading.entity.UserEntity;
import com.trading.enums.OrderStatus;
import com.trading.enums.OrderType;
import com.trading.repository.OrderItemRepository;
import com.trading.repository.OrderRepository;
import com.trading.service.OrderService;
import com.trading.service.WalletService;

import jakarta.transaction.Transactional;

public class OrderServiceImpl implements OrderService{
	
	@Autowired
	private OrderRepository orderRepository;
	
	@Autowired
	private OrderItemRepository orderItemRepository;
	
	@Autowired
	private WalletService walletService;
	

	@Override
	public OrderEntity createOrder(UserEntity user, OrderItemEntity orderItem, OrderType orderType) {
		BigDecimal price = orderItem.getCoin()
	            .getCurrentPrice()
	            .multiply(BigDecimal.valueOf(orderItem.getQuantity()));
		
		OrderEntity order= new OrderEntity();
		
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
		
		return orderRepository.findById(orderId).orElseThrow(()->new Exception("order not found"));
	}

	@Override
	public List<OrderEntity> getAllOrdersOfUser(Long userId, OrderType orderType, String assetSymbol) {
		return orderRepository.findByUserId(userId);
	}

	@Override
	public OrderItemEntity createOrderItem(CoinEntity coin, double quantity, BigDecimal buyPrice, BigDecimal sellPrice) {
		OrderItemEntity orderItem = new OrderItemEntity();
		orderItem.setCoin(coin);
		orderItem.setQuantity(quantity);
		orderItem.setBuyPrice(buyPrice);
		orderItem.setSellPrice(sellPrice);
		return orderItemRepository.save(orderItem);
	}
	
	@Transactional
	@Override
	public OrderEntity buyAsset(CoinEntity coin, double quantity, UserEntity user ) throws Exception {
		if(quantity<=0) {
			throw new Exception("qauntity should be > 0");
		}
		BigDecimal buyPrice= coin.getCurrentPrice();
		OrderItemEntity orderItem= createOrderItem(coin, quantity, buyPrice,ZERO);
		OrderEntity order= createOrder(user, orderItem, BUY);
		orderItem.setOrder(order);
		
		walletService.payOrderPayment(order, user);
		
		order.setStatus(SUCCESS);
		order.setOrderType(BUY);
		return orderRepository.save(order);
	}
	
	
	@Transactional
	@Override
	public OrderEntity sellAsset(CoinEntity coin, double quantity, UserEntity user ) throws Exception {
		if(quantity<=0) {
			throw new Exception("qauntity should be > 0");
		}
		BigDecimal sellPrice= coin.getCurrentPrice();
		
		BigDecimal buyPrice= assestToSell.getPrice();
		
		OrderItemEntity orderItem= createOrderItem(coin, quantity,buyPrice ,sellPrice);
		OrderEntity order= createOrder(user, orderItem, SELL);
		orderItem.setOrder(order);
		
		if(assetToSell.getQuantity()>=quantity) {
			order.setStatus(SUCCESS);
			order.setOrderType(SELL);
			OrderEntity savedOrder= orderRepository.save(order);
			walletService.payOrderPayment(order, user);
			Asset updateAsset= assetService.updateAssest(assetToSell.getId(),-quantity);
			if(updatedAsset.getQuantity()*coin.getCurrentPrice()<=1) {
				assetService.deleteAsset(updateAsset.getId);
			}
			return savedOrder;
		}
		
		throw new Exception("Insufficient quantity to sell");
	}
	
	@Transactional
	@Override
	public OrderEntity processOrder(CoinEntity coin, double quantity, OrderType orderType, UserEntity user) {
		if(orderType== BUY) {
			return buyAsset(coin,quantity,user);
		}
		
		else if(orderType.equals(SELL)) {
			return sellAsset(coin, quantity, user);
		}
		throw new Exception("Invalid order type");
	}

}
