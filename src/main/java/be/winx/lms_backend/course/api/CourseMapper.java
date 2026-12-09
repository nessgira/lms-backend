package be.winx.lms_backend.course.api;

import be.winx.lms_backend.generated.model.CourseDto;
import be.winx.lms_backend.course.domain.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    public CourseDto toDto(Course course) {
        return new CourseDto(
                course.getId(),
                course.getName()
        );
    }
}
