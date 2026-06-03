
package com.laptopmall.controller;

import com.laptopmall.dao.BrandDAO;
import com.laptopmall.dao.ProductDAO;
import com.laptopmall.entity.Brand;
import com.laptopmall.entity.Product;
import com.laptopmall.entity.User;
import com.laptopmall.page.PageInfo;
import com.laptopmall.page.QueryObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Controller
public class ProductController {

    @Autowired
    private ProductDAO productDAO;

    @Autowired
    private BrandDAO brandDAO;

    @GetMapping("/product_list")
    public String listProducts(HttpServletRequest req, HttpSession session,
                              @RequestParam(value = "keyword", required = false) String keyword,
                              @RequestParam(value = "brand_id", required = false) String brandIdStr,
                              @RequestParam(value = "current_page", required = false) String curPageStr) {
        User user = (User) session.getAttribute("CURRENT_USER");
        keyword = keyword == null ? "" : keyword;
        brandIdStr = brandIdStr == null ? "0" : brandIdStr;
        
        QueryObject qo = new QueryObject(keyword, Integer.parseInt(brandIdStr));
        if (curPageStr != null) {
            qo.setCurrentPage(Integer.parseInt(curPageStr));
        }
        
        PageInfo<Product> pageInfo = productDAO.listProducts(qo);
        req.setAttribute("pageInfo", pageInfo);
        
        List<Brand> brands = brandDAO.listBrands();
        req.setAttribute("brands", brands);
        req.setAttribute("qo", qo);
        
        if (user.getRole() == 1) {
            return "backend/product_list";
        } else {
            return "portal/product_list";
        }
    }

    @PostMapping("/product_list")
    public String listProductsPost(HttpServletRequest req, HttpSession session,
                                   @RequestParam(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "brand_id", required = false) String brandIdStr,
                                   @RequestParam(value = "current_page", required = false) String curPageStr) {
        return listProducts(req, session, keyword, brandIdStr, curPageStr);
    }

    @GetMapping("/edit_product")
    public String editProduct(HttpServletRequest req,
                              @RequestParam(value = "id", required = false) String idStr) {
        if (idStr != null && !"".equals(idStr)) {
            Product product = productDAO.getProductById(Integer.parseInt(idStr));
            req.setAttribute("prod", product);
        }
        List<Brand> brands = brandDAO.listBrands();
        req.setAttribute("brands", brands);
        return "backend/product_edit";
    }

    @PostMapping("/save_product")
    public String saveProduct(HttpServletRequest req,
                              @RequestParam(value = "product_id", required = false) String productId,
                              @RequestParam("product_name") String productName,
                              @RequestParam("brand_id") Integer brandId,
                              @RequestParam("detail") String detail,
                              @RequestParam("stock") Integer stock,
                              @RequestParam("price") BigDecimal price,
                              @RequestParam(value = "product_image", required = false) MultipartFile productImage) {
        
        Product product = new Product();
        product.setName(productName);
        product.setBrandId(brandId);
        product.setDetail(detail);
        product.setStock(stock);
        product.setPrice(price);
        
        if (productId != null && !"".equals(productId)) {
            product.setId(Integer.parseInt(productId));
        }
        
        if (productImage != null && !productImage.isEmpty()) {
            String allowedTypes = "png;PNG;jpg;JPG;jpeg;JPEG";
            String extension = getFileExtension(productImage.getOriginalFilename());
            
            if (!Arrays.asList(allowedTypes.split(";")).contains(extension)) {
                req.setAttribute("info", "请上传正确的图片格式！");
                String str = product.getId() == null ? "" : "?id=" + product.getId();
                return "redirect:/edit_product" + str;
            }
            
            String storageName = UUID.randomUUID().toString() + "." + extension;
            String storageDir = req.getServletContext().getRealPath("/images");
            File destFile = new File(storageDir, storageName);
            
            try {
                productImage.transferTo(destFile);
                product.setImage(storageName);
            } catch (IOException e) {
                e.printStackTrace();
                req.setAttribute("info", "图片上传失败");
                return "redirect:/edit_product?id=" + product.getId();
            }
        } else if (product.getId() != null) {
            product.setImage(productDAO.getProductById(product.getId()).getImage());
        }
        
        if (product.getId() == null) {
            productDAO.insertProduct(product);
            req.setAttribute("info", "新增商品成功");
        } else {
            productDAO.updateProduct(product);
            req.setAttribute("info", "更新商品成功");
        }
        
        return "backend/product_edit";
    }

    @GetMapping("/del_product")
    public String deleteProduct(@RequestParam("id") Integer id) {
        productDAO.deleteProductById(id);
        return "redirect:/product_list";
    }

    @PostMapping("/del_product")
    public String deleteProductPost(@RequestParam("id") Integer id) {
        return deleteProduct(id);
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
