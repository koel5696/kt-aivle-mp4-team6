package com.aivle.bookapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:controller-check",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "spring.h2.console.enabled=false"
})
class ControllerIntegrationTests {

    private static final String BOOK = """
            {"title":"책 제목","author":"저자","content":"책 본문"}
            """;
    private static final String SIGNUP = """
            {"email":"%s","password":"password-123","passwordConfirm":"password-123",
             "name":"테스트","role":"ADMIN"}
            """;
    private static final String SIGNIN = """
            {"email":"%s","password":"password-123"}
            """;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void loginRotatesSessionAndCsrfAndLogoutInvalidatesSession() throws Exception {
        String email = "session@example.test";
        SessionRequest anonymous = csrf(null);
        mvc.perform(withSession(post("/auth/signup"), anonymous)
                        .contentType(MediaType.APPLICATION_JSON).content(SIGNUP.formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(withSession(post("/auth/signup"), anonymous)
                        .contentType(MediaType.APPLICATION_JSON).content(SIGNUP.formatted(email)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
        mvc.perform(withSession(post("/auth/signin"), anonymous)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SIGNIN.formatted(email).replace("password-123", "incorrect")))
                .andExpect(status().isUnauthorized());

        String anonymousId = anonymous.session().getId();
        MockHttpSession signedIn = signIn(email, anonymous);
        assertThat(signedIn.getId()).isNotEqualTo(anonymousId);
        assertThat(signedIn.getAttribute("LOGIN_USER_ID")).isInstanceOf(Long.class);
        mvc.perform(get("/users/me").session(signedIn))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));
        mvc.perform(post("/books").session(signedIn)
                        .header(anonymous.headerName(), anonymous.token())
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK))
                .andExpect(status().isForbidden());

        SessionRequest signedInRequest = csrf(signedIn);
        mvc.perform(withSession(post("/auth/signout"), signedInRequest))
                .andExpect(status().isNoContent());
        assertThat(signedIn.isInvalid()).isTrue();
        mvc.perform(get("/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void authSessionIsSharedWithBookAndLikeEndpoints() throws Exception {
        mvc.perform(get("/books?page=0")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
        mvc.perform(get("/books/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
        mvc.perform(withSession(post("/books"), csrf(null))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK))
                .andExpect(status().isUnauthorized());

        SessionRequest owner = signUpAndSignIn("owner@example.test");
        SessionRequest reader = signUpAndSignIn("reader@example.test");
        MvcResult created = mvc.perform(withSession(post("/books"), owner)
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK))
                .andExpect(status().isCreated()).andReturn();
        Number id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        String bookPath = "/books/" + id;

        mvc.perform(get("/users/me/books").session(owner.session()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id.intValue()));
        String likesPath = bookPath + "/likes";
        mvc.perform(withSession(post(likesPath), reader)).andExpect(status().isCreated());
        mvc.perform(get("/users/me/liked-books?page=1&limit=1").session(reader.session()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id.intValue()));
        mvc.perform(withSession(delete(likesPath), reader)).andExpect(status().isNoContent());
        mvc.perform(get("/users/me/liked-books").session(reader.session()))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(withSession(delete(bookPath), owner)).andExpect(status().isNoContent());
        mvc.perform(get(bookPath)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("BOOK_NOT_FOUND"));
    }

    private SessionRequest signUpAndSignIn(String email) throws Exception {
        SessionRequest anonymous = csrf(null);
        mvc.perform(withSession(post("/auth/signup"), anonymous)
                        .contentType(MediaType.APPLICATION_JSON).content(SIGNUP.formatted(email)))
                .andExpect(status().isCreated());
        return csrf(signIn(email, anonymous));
    }

    private MockHttpSession signIn(String email, SessionRequest anonymous) throws Exception {
        MvcResult result = mvc.perform(withSession(post("/auth/signin"), anonymous)
                        .contentType(MediaType.APPLICATION_JSON).content(SIGNIN.formatted(email)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist()).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private SessionRequest csrf(MockHttpSession session) throws Exception {
        MockHttpServletRequestBuilder request = get("/auth/csrf");
        if (session != null) {
            request.session(session);
        }
        MvcResult result = mvc.perform(request).andExpect(status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        return new SessionRequest((MockHttpSession) result.getRequest().getSession(false),
                JsonPath.read(body, "$.headerName"), JsonPath.read(body, "$.token"));
    }

    private MockHttpServletRequestBuilder withSession(
            MockHttpServletRequestBuilder request, SessionRequest session
    ) {
        return request.session(session.session()).header(session.headerName(), session.token())
                .with(httpRequest -> {
                    httpRequest.setRequestedSessionId(session.session().getId());
                    httpRequest.setRequestedSessionIdValid(true);
                    return httpRequest;
                });
    }

    private record SessionRequest(MockHttpSession session, String headerName, String token) {}
}
