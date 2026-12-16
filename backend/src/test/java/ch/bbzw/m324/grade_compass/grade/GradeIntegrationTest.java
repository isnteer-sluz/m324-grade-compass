package ch.bbzw.m324.grade_compass.grade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import ch.bbzw.m324.grade_compass.subject.Subject;
import ch.bbzw.m324.grade_compass.subject.SubjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
class GradeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GradeRepository repository;

    @Autowired
    private SubjectRepository subjectRepository;

    private Long subjectId;

    @BeforeEach
    void prepareDatabase() {
        repository.deleteAll();
        subjectRepository.deleteAll();

        Subject subject = subjectRepository.save(new Subject("Mathe"));
        subjectId = subject.getId();
    }

    @Test
    void createThenList_showsCreatedGrade() throws Exception {
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"subjectId\":" + subjectId + ", \"value\":5.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.subjectId").value(subjectId))
                .andExpect(jsonPath("$.value").value(5.5));

        mockMvc.perform(get("/api/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].subjectId").value(subjectId))
                .andExpect(jsonPath("$[0].value").value(5.5));

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void create_invalidGrade_returns400AndStoresNothing() throws Exception {
        mockMvc.perform(post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"subjectId\":" + subjectId + ", \"value\":7.0}"))
                .andExpect(status().isBadRequest());

        assertThat(repository.count()).isZero();
    }

    @Test
    void create_valueWithMoreThanTwoDecimalPlaces_isStoredRounded() throws Exception {
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":5.678}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value(5.68));

        assertThat(repository.findAll())
                .extracting(Grade::getValue)
                .containsExactly(5.68);
    }

    @Test
    void create_unknownSubject_returns201AndStoresGrade() throws Exception {
        Long unknownSubjectId = -1L;
        assertThat(subjectRepository.existsById(unknownSubjectId)).isFalse();

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + unknownSubjectId + ",\"value\":5.0}"))
                .andExpect(status().isCreated());

        assertThat(repository.findAll())
                .extracting(Grade::getSubjectId)
                .containsExactly(unknownSubjectId);
    }
}