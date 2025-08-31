package com.techacademy.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.techacademy.entity.User;
import com.techacademy.service.UserService;

@WebMvcTest(UserController.class)
@Import(UserControllerTest.TestConfig.class) // @MockBeanを使わずテスト用サービスを注入
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** getList() の要求どおりの検証 */
    @WithMockUser(username = "tester", roles = {"USER"}) // ★ 擬似ログイン（セキュリティ有効のまま通す）
    @Test
    void getList_shouldReturn200_andModelHasUserlist_andNoErrors_andViewIsUserList_andListHas3ItemsWithExpectedIdAndName() throws Exception {

        // 実行 & 画面検証
        MvcResult result = mockMvc.perform(get("/user/list"))
                // HTTPステータス 200 OK
                .andExpect(status().isOk())
                // Modelに "userlist" が含まれる
                .andExpect(model().attributeExists("userlist"))
                // Modelにエラーが無い
                .andExpect(model().hasNoErrors())
                // view名が "user/list"
                .andExpect(view().name("user/list"))
                .andReturn();

        // Modelから userlist を取り出し
        @SuppressWarnings("unchecked")
        List<User> userlist = (List<User>) result.getModelAndView().getModel().get("userlist");

        // 件数が3件
        assertThat(userlist).isNotNull();
        assertThat(userlist).hasSize(3);

        // id と name を検証（テスト用スタブの想定値）
        assertThat(userlist.get(0).getId()).isEqualTo(1);
        assertThat(userlist.get(0).getName()).isEqualTo("山田太郎");

        assertThat(userlist.get(1).getId()).isEqualTo(2);
        assertThat(userlist.get(1).getName()).isEqualTo("山田花子");

        assertThat(userlist.get(2).getId()).isEqualTo(3);
        assertThat(userlist.get(2).getName()).isEqualTo("佐藤次郎");
    }

    /** @MockBean を使わず UserService を差し替えるためのミニマル構成 */
    @TestConfiguration
    static class TestConfig {
        @Bean
        UserService userServiceStub() {
            return new UserServiceStub();
        }
    }

    /** Controller が依存する UserService のスタブ実装（DB未使用） */
    static class UserServiceStub extends UserService {
        UserServiceStub() { super(null); } // 親コンストラクタの要件に合わせてnull渡し（未使用）

        @Override
        public List<User> getUserList() {
            List<User> list = new ArrayList<>();
            User u1 = new User(); u1.setId(1); u1.setName("山田太郎");
            User u2 = new User(); u2.setId(2); u2.setName("山田花子");
            User u3 = new User(); u3.setId(3); u3.setName("佐藤次郎");
            list.add(u1); list.add(u2); list.add(u3);
            return list;
        }
    }
}
