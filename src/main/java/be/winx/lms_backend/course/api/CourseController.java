package be.winx.lms_backend.course.api;

import be.winx.lms_backend.course.api.dto.CourseDto;
import be.winx.lms_backend.course.domain.requests.CreateCourseRequest;
import be.winx.lms_backend.course.service.CourseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/courses")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;
    private final CourseMapper courseMapper;

    public CourseController(CourseService courseService, CourseMapper courseMapper) {
        this.courseService = courseService;
        this.courseMapper = courseMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('COACH')")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseDto createCourse(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid CreateCourseRequest createCourse) {
        log.info("POST /courses called by keycloakId={}", jwt.getSubject());
        return courseMapper.toDto(courseService.createCourse(createCourse.name()));
    }
}
