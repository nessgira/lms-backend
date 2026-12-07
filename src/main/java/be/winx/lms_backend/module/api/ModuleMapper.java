package be.winx.lms_backend.module.api;

import be.winx.lms_backend.module.api.dto.ModuleDto;
import be.winx.lms_backend.module.domain.CourseModule;
import org.springframework.stereotype.Component;

@Component
public class ModuleMapper {

    public ModuleDto toDto(CourseModule module) {
        return new ModuleDto(module.getId(), module.getName(), module.getCourse().getId());
    }
}
