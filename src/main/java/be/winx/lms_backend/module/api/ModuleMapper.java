package be.winx.lms_backend.module.api;

import be.winx.lms_backend.module.api.dto.ModuleDto;
import be.winx.lms_backend.module.domain.LearningModule;
import org.springframework.stereotype.Component;

@Component
public class ModuleMapper {

    public ModuleDto toDto(LearningModule module) {
        return new ModuleDto(module.getId(), module.getName());
    }
}
