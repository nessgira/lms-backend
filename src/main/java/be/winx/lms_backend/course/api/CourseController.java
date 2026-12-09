package be.winx.lms_backend.course.api;

import be.winx.lms_backend.common.exception.NotImplementedException;
import be.winx.lms_backend.common.security.CurrentUser;
import be.winx.lms_backend.course.service.CourseService;
import be.winx.lms_backend.generated.api.CoursesApi;
import be.winx.lms_backend.generated.model.CourseContentDto;
import be.winx.lms_backend.generated.model.CourseDto;
import be.winx.lms_backend.generated.model.NameRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Implements {@link CoursesApi}, which is generated from {@code lms-api.yml}.
 * Paths, status codes, request validation and DTOs all come from the contract:
 * to change them, change the yml. Only security and the logic live here.
 */
@RestController
public class CourseController implements CoursesApi {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;
    private final CourseMapper courseMapper;
    private final CurrentUser currentUser;

    public CourseController(CourseService courseService, CourseMapper courseMapper, CurrentUser currentUser) {
        this.courseService = courseService;
        this.courseMapper = courseMapper;
        this.currentUser = currentUser;
    }

    @Override
    @PreAuthorize("hasRole('COACH')")
    public CourseDto createCourse(NameRequest nameRequest) {
        log.info("POST /api/courses called by keycloakId={}", currentUser.keycloakId());
        return courseMapper.toDto(courseService.createCourse(nameRequest.name()));
    }

    @Override
    public List<CourseDto> getCourses() {
        log.info("GET /api/courses called by keycloakId={}", currentUser.keycloakId());
        return courseService.getCourses().stream()
                .map(courseMapper::toDto)
                .toList();
    }

    @Override
    public CourseDto getCourse(UUID courseId) {
        log.info("GET /api/courses/{} called by keycloakId={}", courseId, currentUser.keycloakId());
        return courseMapper.toDto(courseService.getCourse(courseId));
    }

    @Override
    @PreAuthorize("hasRole('COACH')")
    public CourseDto renameCourse(UUID courseId, NameRequest nameRequest) {
        log.info("PUT /api/courses/{} called by keycloakId={}", courseId, currentUser.keycloakId());
        return courseMapper.toDto(courseService.renameCourse(courseId, nameRequest.name()));
    }

    @Override
    public CourseContentDto getCourseContent(UUID courseId) {
        log.info("GET /api/courses/{}/content called by keycloakId={}", courseId, currentUser.keycloakId());
        throw new NotImplementedException("getCourseContent");
    }
}
