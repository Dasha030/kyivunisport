package ua.kpi.kyivunisport;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import ua.kpi.kyivunisport.auth.AppUser;
import ua.kpi.kyivunisport.auth.AppUserRepository;
import ua.kpi.kyivunisport.auth.Role;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Спільні допоміжні методи компонентних тестів: створення користувачів і отримання JWT через реальний ендпоінт входу. */
abstract class ApiTestSupport {
    protected static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    protected static final String PASSWORD = "password123";

    @Autowired protected MockMvc mvc;
    @Autowired protected AppUserRepository users;
    @Autowired protected PasswordEncoder encoder;

    protected void ensureUser(String email, Role role) {
        if (users.findByEmail(email).isEmpty()) {
            users.save(new AppUser(email, encoder.encode(PASSWORD), role));
        }
    }

    protected String bearer(String email, Role role) throws Exception {
        ensureUser(email, role);
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(body, "$.token");
    }
}
