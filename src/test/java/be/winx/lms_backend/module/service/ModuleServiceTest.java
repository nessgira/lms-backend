package be.winx.lms_backend.module.service;

import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.course.service.CourseService;
import be.winx.lms_backend.module.repository.ModuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModuleServiceTest {

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private ModuleService moduleService;

    @Test
    void getModulesForCourse_whenCourseDoesNotExist_throwsNotFoundException() {
        UUID courseId = UUID.randomUUID();
        when(courseService.getCourse(courseId)).thenThrow(NotFoundException.courseNotFound(courseId));

        assertThatThrownBy(() -> moduleService.getModulesForCourse(courseId))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(moduleRepository);
    }
}
