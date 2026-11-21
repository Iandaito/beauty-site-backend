 
package com.example.demo.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.CartItemRequest;
import com.example.demo.dto.PaymentRequest;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.PurchaseOrder;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.PurchaseOrderRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;




@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    // 環境変数からStripeの秘密鍵を取得
    @Value("${stripe.secret-key}")
    private String stripeSecretKey;
    
    private final ProductRepository productRepository;
    
    private final PurchaseOrderRepository orderRepository;
    
    public PaymentController(
    		ProductRepository productRepository,PurchaseOrderRepository orderRepository) {
    	 this.productRepository = productRepository;
    	 this.orderRepository =orderRepository;
    }
 
    @PostMapping("/create")
    public Map<String, String> createPayment(
        @RequestBody PaymentRequest request,
        @CookieValue(
        		value ="guestId",
        		required = false)
        String guestId
    )  {

        // ① Reactからカート情報を取得
        List<CartItemRequest> items = request.items();

        if (items == null || items.isEmpty() || items.size() > 50) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "カート情報が不正です"
            );
        }

        // ② 合計金額を計算
        long total = 0L;
        
        List<OrderItem> orderItems= new ArrayList<>();

        for (CartItemRequest item : items) {
        	
        	if(item == null) {
        		throw new ResponseStatusException(
        				HttpStatus.BAD_REQUEST,
        				"商品情報が不正です");
        		}
        	
        	Integer id = item.id();
        	Integer quantity =item.quantity();
        	
            if (id  == null
            		|| quantity == null
            		|| quantity <= 0
            		|| quantity >100) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "商品情報が不正です"
                );
            }
            
	            Product product = productRepository.findById(id)
	            		.orElseThrow(() ->
	            		new ResponseStatusException(
	            				HttpStatus.BAD_REQUEST,
	            				"商品が存在しません"));
            

            Long price = product.getPrice();
            Integer stock = product.getStock();
            

            
            if(stock == null || price == null) {
            	throw new ResponseStatusException(
            			HttpStatus.BAD_REQUEST,
            			"商品情報が不正です");
            }
            

            if(stock < quantity) {
            	
            	throw new ResponseStatusException(
            		HttpStatus.BAD_REQUEST,
            	"在庫が不足しています"
            	);
            }
            
            

           Long subtotal = price*quantity;
           
           total += subtotal;
           
           orderItems.add(
        		   new OrderItem(
        				   product.getId(),
        				   product.getName(),
        				   price,
        				   quantity,
        				   subtotal)
        		   );
           
           
        }

        // ③ 決済金額の確認
        if (total <= 0 || total > 99999999L) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "決済金額が不正です"
            );
        }
        
        String address = request.address();
        
        if(address == null || address.isBlank()) {
        	throw new ResponseStatusException(
        			HttpStatus.BAD_REQUEST,
        			"住所が無効です");
        }
        
        String email = request.email();
        
        if(email ==null || email.isBlank()) {
        	throw new ResponseStatusException(
        			HttpStatus.BAD_REQUEST,
        			"メールアドレスが無効です"
        			);
        }
        
        String name =request.name();
        
        if(name == null || name.isBlank()) {
        	throw new ResponseStatusException(
        			HttpStatus.BAD_REQUEST,
        			"氏名が無効です"
        			);
        }
        
        String phonenumber = request.phonenumber();
        
        if(phonenumber == null || phonenumber.isBlank()) {
        	throw new ResponseStatusException(
        			HttpStatus.BAD_REQUEST,
        			"電話番号が無効です");
        }
        
        PurchaseOrder order = new PurchaseOrder(total,name,email,address,phonenumber,guestId);
        

        
        for(OrderItem orderItem : orderItems) {
        	order.addItem(orderItem);
        }
        
        orderRepository.save(order);

        // ④ Stripeの秘密鍵を設定
        Stripe.apiKey = stripeSecretKey;
        
        try {
        
        
        // ⑤ Stripeの決済情報を作成
        PaymentIntentCreateParams params =
            PaymentIntentCreateParams.builder()
                .setAmount(total)
                .setCurrency("jpy")
                .build();

        PaymentIntent paymentIntent =
            PaymentIntent.create(params);
       
        
        order.setStripePaymentIntentId(
        		paymentIntent.getId()
        		);
        
       
        
        orderRepository.save(order);
        

        // ⑥ clientSecretをReactに返す
        return Map.of(
            "clientSecret",
            paymentIntent.getClientSecret()
        );
        
        }catch(StripeException e) {
        	
        	order.setStatus("FAILED");
        	
        	orderRepository.save(order);
        	
        	throw new ResponseStatusException(
        			HttpStatus.BAD_GATEWAY,
        			"決済情報の作成に失敗しました",
        	e
        	);
        	
        }
    }
}
