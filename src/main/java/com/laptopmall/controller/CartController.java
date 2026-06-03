
package com.laptopmall.controller;

import com.laptopmall.dao.CartDAO;
import com.laptopmall.dao.ProductDAO;
import com.laptopmall.entity.Cart;
import com.laptopmall.entity.Product;
import com.laptopmall.entity.User;
import com.laptopmall.vo.CartProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CartController {

    @Autowired
    private CartDAO cartDAO;

    @Autowired
    private ProductDAO productDAO;

    @GetMapping("/add_to_cart")
    public String addToCart(HttpSession session,
                           @RequestParam("product_id") Integer productId,
                           @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        User user = (User) session.getAttribute("CURRENT_USER");
        Cart cart = cartDAO.getCartByProductIdAndUserId(user.getId(), productId);
        
        if (cart == null) {
            Cart newCart = new Cart();
            newCart.setProductId(productId);
            newCart.setQuantity(quantity);
            newCart.setUserId(user.getId());
            cartDAO.insertCart(newCart);
        } else {
            cartDAO.updateQuantityByCartId(cart.getId(), cart.getQuantity() + quantity);
        }
        
        return "portal/add_cart_success";
    }

    @PostMapping("/add_to_cart")
    public String addToCartPost(HttpSession session,
                                @RequestParam("product_id") Integer productId,
                                @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        return addToCart(session, productId, quantity);
    }

    @GetMapping("/list_cart")
    public String listCarts(HttpServletRequest req, HttpSession session) {
        User user = (User) session.getAttribute("CURRENT_USER");
        List<Cart> carts = cartDAO.listCartByUserId(user.getId());
        List<CartProductVO> cartProductVOs = new ArrayList<>();
        BigDecimal cartTotalPrice = new BigDecimal("0");
        
        for (Cart cart : carts) {
            CartProductVO cartProductVO = new CartProductVO();
            Product product = productDAO.getProductById(cart.getProductId());
            
            cartProductVO.setProductName(product.getName());
            cartProductVO.setProductImage(product.getImage());
            cartProductVO.setProductDetail(product.getDetail());
            cartProductVO.setProductStock(product.getStock());
            cartProductVO.setProductPrice(product.getPrice());
            cartProductVO.setQuantity(cart.getQuantity());
            
            BigDecimal prodSum = product.getPrice().multiply(new BigDecimal(cart.getQuantity().toString()));
            cartTotalPrice = cartTotalPrice.add(prodSum);
            cartProductVO.setCartId(cart.getId());
            cartProductVOs.add(cartProductVO);
        }
        
        req.setAttribute("cartTotalPrice", cartTotalPrice);
        req.setAttribute("cartProds", cartProductVOs);
        return "portal/shop_cart";
    }

    @PostMapping("/list_cart")
    public String listCartsPost(HttpServletRequest req, HttpSession session) {
        return listCarts(req, session);
    }

    @GetMapping("/delete_cart")
    public String deleteCart(@RequestParam("id") Integer id) {
        cartDAO.deleteByCartId(id);
        return "redirect:/list_cart";
    }

    @PostMapping("/delete_cart")
    public String deleteCartPost(@RequestParam("id") Integer id) {
        return deleteCart(id);
    }

    @GetMapping("/change_quantity")
    public String changeQuantity(@RequestParam("quantity") Integer quantity,
                                 @RequestParam("cart_id") Integer cartId) {
        cartDAO.updateQuantityByCartId(cartId, quantity);
        return "redirect:/list_cart";
    }

    @PostMapping("/change_quantity")
    public String changeQuantityPost(@RequestParam("quantity") Integer quantity,
                                      @RequestParam("cart_id") Integer cartId) {
        return changeQuantity(quantity, cartId);
    }
}
