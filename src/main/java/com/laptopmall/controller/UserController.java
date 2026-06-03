
package com.laptopmall.controller;

import com.laptopmall.dao.UserDAO;
import com.laptopmall.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

    @Autowired
    private UserDAO userDAO;

    @PostMapping("/login")
    public String login(HttpServletRequest req, HttpSession session,
                       @RequestParam("login_name") String loginName,
                       @RequestParam("password") String password) {
        User user = userDAO.getUserByLoginNameAndPassword(loginName, password);
        if (user == null) {
            req.setAttribute("errMsg", "账号或密码错误");
            return "login";
        } else {
            session.setAttribute("CURRENT_USER", user);
            return "redirect:/product_list";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/register")
    public String register(HttpServletRequest req,
                          @RequestParam("login_name") String loginName,
                          @RequestParam("password") String password,
                          @RequestParam("check_password") String checkPassword) {
        if (!password.equals(checkPassword)) {
            req.setAttribute("pwdMsg", "前后密码不一致");
            return "register";
        }
        if (userDAO.getUserByLoginName(loginName) != null) {
            req.setAttribute("loginNameMsg", "用户名已存在，请重新输入");
            return "register";
        }
        User user = new User();
        user.setLoginName(loginName);
        user.setPassword(password);
        userDAO.insertUser(user);
        req.setAttribute("loginNameMsg", "注册成功");
        return "register";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/save_user")
    public String saveUserInfo(HttpServletRequest req, HttpSession session,
                              @RequestParam("real_name") String realName,
                              @RequestParam("phone") String phone,
                              @RequestParam("address") String address) {
        User user = (User) session.getAttribute("CURRENT_USER");
        user.setRealName(realName);
        user.setPhone(phone);
        user.setAddress(address);
        userDAO.updateUser(user);
        req.setAttribute("info", "保存成功");
        return "portal/user_info";
    }

    @GetMapping("/user_info")
    public String userInfoPage() {
        return "portal/user_info";
    }
}
