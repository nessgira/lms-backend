package be.winx.lms_backend.course.service;

import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void getCourse_whenCourseDoesNotExist_throwsNotFoundException() {
        UUID courseId = UUID.randomUUID();
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourse(courseId))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(courseId.toString());
    }

    @Test
    void renameCourse_whenCourseExists_changesTheName() {
        UUID courseId = UUID.randomUUID();
        Course course = new Course("Java Fundamentals");
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        Course renamed = courseService.renameCourse(courseId, "Java Advanced");

        assertThat(renamed.getName()).isEqualTo("Java Advanced");
    }

    @Test
    void renameCourse_whenCourseDoesNotExist_throwsNotFoundException() {
        UUID courseId = UUID.randomUUID();
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.renameCourse(courseId, "Java Advanced"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(courseId.toString());
    }
}
