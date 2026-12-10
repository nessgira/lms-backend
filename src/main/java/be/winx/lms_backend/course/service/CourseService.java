package be.winx.lms_backend.course.service;

import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.course.domain.Course;
import be.winx.lms_backend.course.repository.CourseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseService.class);

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional
    public Course createCourse(String name) {
        log.info("createCourse called");

        Course created = courseRepository.save(new Course(name));
        log.info("New course {} created", created.getId());
        return created;
    }

    public Course getCourse(UUID id) {
        log.info("getCourse called for id {}", id);
        return courseRepository.findById(id)
                .orElseThrow(() -> NotFoundException.courseNotFound(id));
    }

    public List<Course> getCourses() {
        log.info("getCourses called");
        return courseRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public Course renameCourse(UUID id, String name) {
        log.info("renameCourse called for id={}", id);

        Course course = this.getCourse(id);
        course.rename(name);
        log.info("Course {} renamed", id);
        return course;
    }
}
