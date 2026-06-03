
package com.laptopmall.controller;

import com.laptopmall.dao.CartDAO;
import com.laptopmall.dao.OrderDAO;
import com.laptopmall.dao.OrderItemDAO;
import com.laptopmall.dao.ProductDAO;
import com.laptopmall.entity.Cart;
import com.laptopmall.entity.Order;
import com.laptopmall.entity.OrderItem;
import com.laptopmall.entity.Product;
import com.laptopmall.entity.User;
import com.laptopmall.page.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private CartDAO cartDAO;

    @Autowired
    private ProductDAO productDAO;

    @Autowired
    private OrderDAO orderDAO;

    @Autowired
    private OrderItemDAO orderItemDAO;

    @GetMapping("/submit_order")
    public String submitOrder(HttpServletRequest req, HttpSession session) {
        User user = (User) session.getAttribute("CURRENT_USER");
        List<Cart> carts = cartDAO.listCartByUserId(user.getId());
        
        Order order = new Order();
        order.setUserId(user.getId());
        orderDAO.insertOrder(order);
        
        BigDecimal payment = new BigDecimal("0");
        for (Cart cart : carts) {
            Product product = productDAO.getProductById(cart.getProductId());
            
            OrderItem orderItem = new OrderItem();
            orderItem.setUserId(user.getId());
            orderItem.setOrderId(order.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImage());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(cart.getQuantity());
            
            BigDecimal sum = product.getPrice().multiply(new BigDecimal(cart.getQuantity().toString()));
            orderItem.setTotalPrice(sum);
            orderItemDAO.insertOrderItem(orderItem);
            
            payment = payment.add(sum);
            
            product.setStock(product.getStock() - cart.getQuantity());
            productDAO.updateProduct(product);
        }
        
        order.setPayment(payment);
        orderDAO.updateOrder(order);
        
        cartDAO.deleteCartByUserId(user.getId());
        
        req.setAttribute("orderId", order.getId());
        return "portal/submit_order_success";
    }

    @PostMapping("/submit_order")
    public String submitOrderPost(HttpServletRequest req, HttpSession session) {
        return submitOrder(req, session);
    }

    @GetMapping("/list_order")
    public String listOrders(HttpServletRequest req, HttpSession session,
                            @RequestParam(value = "currentPage", defaultValue = "1") String curPageStr) {
        User user = (User) session.getAttribute("CURRENT_USER");
        
        if (user.getRole() == 1) {
            PageInfo<Order> pageInfo = orderDAO.listOrders(Integer.parseInt(curPageStr), 10);
            BigDecimal salesValue = new BigDecimal("0");
            for (Order order : orderDAO.listOrders()) {
                salesValue = salesValue.add(order.getPayment());
            }
            
            req.setAttribute("pageInfo", pageInfo);
            req.setAttribute("salesValue", salesValue);
            return "backend/order_list";
        } else {
            PageInfo<Order> pageInfo = orderDAO.listOrders(user.getId(), Integer.parseInt(curPageStr), 10);
            req.setAttribute("pageInfo", pageInfo);
            return "portal/order_list";
        }
    }

    @PostMapping("/list_order")
    public String listOrdersPost(HttpServletRequest req, HttpSession session,
                                 @RequestParam(value = "currentPage", defaultValue = "1") String curPageStr) {
        return listOrders(req, session, curPageStr);
    }

    @GetMapping("/order_detail")
    public String orderDetail(HttpServletRequest req, HttpSession session,
                             @RequestParam("order_id") Integer orderId) {
        User user = (User) session.getAttribute("CURRENT_USER");
        
        List<OrderItem> orderItems = orderItemDAO.listOrderItemsByUserIdAndOrderId(user.getId(), orderId);
        req.setAttribute("orderItems", orderItems);
        
        Order order = orderDAO.getOrderById(orderId);
        req.setAttribute("order", order);
        
        return "portal/order_detail";
    }

    @PostMapping("/order_detail")
    public String orderDetailPost(HttpServletRequest req, HttpSession session,
                                  @RequestParam("order_id") Integer orderId) {
        return orderDetail(req, session, orderId);
    }
}
