package be.winx.lms_backend.module.service;

import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.course.repository.CourseRepository;
import be.winx.lms_backend.course.service.CourseService;
import be.winx.lms_backend.module.domain.CourseModule;
import be.winx.lms_backend.module.domain.requests.CreateModuleRequest;
import be.winx.lms_backend.module.repository.ModuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ModuleService {

    private static final Logger log = LoggerFactory.getLogger(ModuleService.class);

    private final ModuleRepository moduleRepository;
    private final CourseService courseService;

    public ModuleService(ModuleRepository moduleRepository, CourseService courseService) {
        this.moduleRepository = moduleRepository;
        this.courseService = courseService;
    }

    @Transactional
    public CourseModule createModule(CreateModuleRequest createModuleRequest, UUID courseId) {
        log.info("createModule called");

        CourseModule created = moduleRepository.save(new CourseModule(
                createModuleRequest.name(),
                courseService.getCourse(courseId)
        ));

        log.info("New module {} created", created.getId());
        return created;
    }

    public List<CourseModule> getModulesForCourse(UUID courseId) {
        log.info("getModulesForCourse called for courseId {}", courseId);

        courseService.getCourse(courseId);

        return moduleRepository.findAllByCourseIdOrderByNameAsc(courseId);
    }


}
