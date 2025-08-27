package com.techacademy.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ModelMap;

import com.techacademy.entity.User;
import com.techacademy.entity.User.Gender;
import com.techacademy.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // Securityを使っている場合でもテスト時はフィルタ無効
@ActiveProfiles("test")                   // 下記の application-test.properties を適用
class UserControllerTestkadai {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository; // 実リポジトリに投入して検証

    @BeforeEach
    void setup() {
        userRepository.deleteAll();

        User u1 = new User();
        u1.setName("キラメキ太郎");
        u1.setGender(Gender.男性);
        u1.setAge(27);
        u1.setEmail("taro.kirameki@mail.com");

        User u2 = new User();
        u2.setName("キラメキ次郎");
        u2.setGender(Gender.男性);
        u2.setAge(22);
        u2.setEmail("jiro.kirameki@mail.com");

        User u3 = new User();
        u3.setName("キラメキ花子");
        u3.setGender(Gender.女性);
        u3.setAge(25);
        u3.setEmail("hanako.kirameki@mail.com");

        userRepository.saveAll(List.of(u1, u2, u3));
    }

    @Test
    void getList_要件通りのモデルとビューを返す() throws Exception {
        var mvcResult = mockMvc.perform(get("/user/list"))
            .andExpect(status().isOk())                     // 1) 200 OK
            .andExpect(model().attributeExists("userlist")) // 2) Modelにuserlist
            .andExpect(model().hasNoErrors())               // 3) Modelにエラーなし
            .andExpect(view().name("user/list"))            // 4) view名
            .andReturn();

        // 5) Modelから userlist を取り出す
        ModelMap map = mvcResult.getModelAndView().getModelMap();
        @SuppressWarnings("unchecked")
        List<User> userlist = (List<User>) map.get("userlist");

        // 6) 件数が3件
        org.junit.jupiter.api.Assertions.assertEquals(3, userlist.size());

        // 7) 1件ずつ取り出し、idとnameを検証
        //   ※ 自動採番の順序ブレを避けるため id 昇順に整列して検証
        userlist.sort(Comparator.comparing(User::getId));

        org.junit.jupiter.api.Assertions.assertEquals(1, userlist.get(0).getId());
        org.junit.jupiter.api.Assertions.assertEquals("キラメキ太郎", userlist.get(0).getName());

        org.junit.jupiter.api.Assertions.assertEquals(2, userlist.get(1).getId());
        org.junit.jupiter.api.Assertions.assertEquals("キラメキ次郎", userlist.get(1).getName());

        org.junit.jupiter.api.Assertions.assertEquals(3, userlist.get(2).getId());
        org.junit.jupiter.api.Assertions.assertEquals("キラメキ花子", userlist.get(2).getName());
    }
}
