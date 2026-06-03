
package com.laptopmall.controller;

import com.laptopmall.dao.BrandDAO;
import com.laptopmall.entity.Brand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class BrandController {

    @Autowired
    private BrandDAO brandDAO;

    @GetMapping("/brand_edit")
    public String brandEditPage() {
        return "backend/brand_edit";
    }

    @PostMapping("/save_brand")
    public String saveBrand(HttpServletRequest req,
                           @RequestParam("brand_name") String brandName) {
        if (brandDAO.getBrandByName(brandName) != null) {
            req.setAttribute("info", "该品类已存在");
        } else {
            Brand brand = new Brand();
            brand.setName(brandName);
            brandDAO.insertBrand(brand);
            req.setAttribute("info", "添加品类成功");
        }
        return "backend/brand_edit";
    }
}
