package com.techacademy.controller;

import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.techacademy.entity.User;
import com.techacademy.service.UserService;

@Controller
@RequestMapping("user")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    /** 一覧画面を表示 */
    @GetMapping("/list")
    public String getList(Model model) {
        model.addAttribute("userlist", service.getUserList());
        return "user/list";
    }

    /** User登録画面を表示 */
    @GetMapping("/register")
    public String getregister(@ModelAttribute User user) {
        return "user/register";
    }

    /** User登録処理 */
    @PostMapping("/register")
    public String postRegister(@Validated @ModelAttribute User user,
                               BindingResult res,
                               Model model) {
        if (res.hasErrors()) {
            return getregister(user);
        }
        service.saveUser(user);
        return "redirect:/user/list";
    }

    /** User更新画面を表示（一覧→更新、または更新エラー戻りの両対応） */
    @GetMapping({"/update/{id}", "/update/{id}/", "/update"})
    public String getUser(@PathVariable(name = "id", required = false) Integer id,
                          @ModelAttribute("user") User user,
                          Model model) {
        if (id != null) {
            // 一覧からの遷移：DBから取得して表示
            model.addAttribute("user", service.getUser(id));
        } else {
            // postUser() からのエラー戻り：直前入力をそのまま再表示
            model.addAttribute("user", user);
        }
        return "user/update";
    }

    /** User更新処理（バリデーションあり） */
    @PostMapping({"/update/{id}", "/update/{id}/"})
    public String postUser(@PathVariable("id") Integer id,
                           @Validated @ModelAttribute("user") User user,
                           BindingResult res,
                           Model model) {
        // URLの id を優先して設定（改ざん・未送信対策）
        user.setId(id);

        if (res.hasErrors()) {
            // エラー時は同画面へ。id=null で getUser() に「POSTからの戻り」を知らせる
            return getUser(null, user, model);
        }
        service.saveUser(user);
        return "redirect:/user/list";
    }

    /** User削除処理（一覧からの一括削除） */
    @PostMapping(path="list", params="deleteRun")
    public String deleteRun(@RequestParam(name="idck") Set<Integer> idck, Model model) {
        service.deleteUser(idck);
        return "redirect:/user/list";
    }
}
