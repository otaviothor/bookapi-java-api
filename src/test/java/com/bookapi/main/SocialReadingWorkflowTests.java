package com.bookapi.main;

import com.bookapi.main.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Integration coverage for catalog, shelf privacy, friendship, and reviews. */
@SpringBootTest
@AutoConfigureMockMvc
class SocialReadingWorkflowTests {

    private static final AtomicLong SEQUENCE = new AtomicLong();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void catalogShelfFriendshipAndReviewWorkflow() throws Exception {
        Account owner = register("Owner");
        Account friend = register("Friend");
        String ownerToken = owner.token();
        String friendToken = friend.token();

        MvcResult createdBook = mockMvc.perform(post("/api/books")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"The Example Book",
                                  "author":"A. Writer",
                                  "description":"A sample book"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String bookId = responseValue(createdBook, "id");

        mockMvc.perform(post("/api/books")
                        .header("Authorization", bearer(friendToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" the example book ","author":"a. writer"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/books")
                        .header("Authorization", bearer(friendToken))
                        .param("query", "example")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(bookId));

        MvcResult shelfEntry = mockMvc.perform(post("/api/users/me/shelf")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":%s,"status":"READING"}
                                """.formatted(bookId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("READING"))
                .andExpect(jsonPath("$.visibility").value("PRIVATE"))
                .andReturn();
        String entryId = responseValue(shelfEntry, "id");

        mockMvc.perform(get("/api/users/{id}/shelf", owner.id())
                        .header("Authorization", bearer(friendToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(patch("/api/users/me/shelf/{id}", entryId)
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"visibility":"FRIENDS"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visibility").value("FRIENDS"));

        mockMvc.perform(post("/api/users/me/friend-requests")
                        .header("Authorization", bearer(friendToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addresseeId":%s}
                                """.formatted(owner.id())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/users/me/friend-requests/outgoing")
                        .header("Authorization", bearer(friendToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].addresseeName").value("Owner"));

        mockMvc.perform(get("/api/users?query=Owner")
                        .header("Authorization", bearer(friendToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Owner"))
                .andExpect(jsonPath("$.content[0].email").doesNotExist());

        MvcResult incoming = mockMvc.perform(get("/api/users/me/friend-requests/incoming")
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[0].requesterName").value("Friend"))
                .andReturn();
        String friendshipId = responseValue(incoming, "[0].id");

        mockMvc.perform(post("/api/users/me/friend-requests/{id}/accept", friendshipId)
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/users/me/friends")
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].friendshipId").value(Long.parseLong(friendshipId)))
                .andExpect(jsonPath("$[0].name").value("Friend"));

        mockMvc.perform(get("/api/users/{id}/shelf", owner.id())
                        .header("Authorization", bearer(friendToken))
                        .param("status", "READING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(entryId));

        mockMvc.perform(post("/api/users/me/shelf/{id}/review", entryId)
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating":5,"content":"An excellent read"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(put("/api/users/me/shelf/{id}/review", entryId)
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating":4,"content":"Still a good read"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(4));

        mockMvc.perform(get("/api/users/{id}/reviews", owner.id())
                        .header("Authorization", bearer(friendToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(delete("/api/users/me/friend-requests/{id}", friendshipId)
                        .header("Authorization", bearer(friendToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}/shelf", owner.id())
                        .header("Authorization", bearer(friendToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/api/shelf-entries/{id}/review", entryId)
                        .header("Authorization", bearer(friendToken)))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/users/me/shelf/{id}/review", entryId)
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/users/me/shelf/{id}", entryId)
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsInvalidPagingDuplicateShelfAndFriendRequestAbuse() throws Exception {
        Account first = register("Reader");
        Account second = register("Other Reader");
        String firstToken = first.token();
        String secondToken = second.token();
        Long firstId = first.id();

        MvcResult book = mockMvc.perform(post("/api/books")
                        .header("Authorization", bearer(firstToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Paging Book","author":"Test Author"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String bookId = responseValue(book, "id");

        mockMvc.perform(post("/api/users/me/shelf")
                        .header("Authorization", bearer(firstToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":%s}
                                """.formatted(bookId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users/me/shelf")
                        .header("Authorization", bearer(firstToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId":%s}
                                """.formatted(bookId)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/books?size=101").header("Authorization", bearer(firstToken)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/users/me/friend-requests")
                        .header("Authorization", bearer(firstToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addresseeId":%s}
                                """.formatted(firstId)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/users/me/friend-requests")
                        .header("Authorization", bearer(firstToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addresseeId":%s}
                                """.formatted(second.id())))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users/me/friend-requests")
                        .header("Authorization", bearer(secondToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addresseeId":%s}
                                """.formatted(firstId)))
                .andExpect(status().isConflict());
    }

    private Account register(String name) throws Exception {
        long sequence = SEQUENCE.incrementAndGet();
        String email = name.toLowerCase().replace(" ", "") + sequence + "@example.com";
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","email":"%s","password":"correct-horse"}
                                """.formatted(name, email)))
                .andExpect(status().isCreated())
                .andReturn();
        return new Account(
                users.findByEmail(email).orElseThrow().getId(),
                responseValue(result, "accessToken")
        );
    }

    private String responseValue(MvcResult result, String jsonPath) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        for (String part : jsonPath.split("\\.")) {
            if (part.startsWith("[") && part.endsWith("]")) {
                node = node.get(Integer.parseInt(part.substring(1, part.length() - 1)));
            } else {
                node = node.get(part);
            }
        }
        return node.asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private record Account(Long id, String token) {
    }
}
