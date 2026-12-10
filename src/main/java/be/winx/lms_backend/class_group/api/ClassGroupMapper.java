package be.winx.lms_backend.class_group.api;

import be.winx.lms_backend.class_group.api.dto.ClassGroupDto;
import be.winx.lms_backend.class_group.domain.ClassGroup;
import org.springframework.stereotype.Component;

@Component
public class ClassGroupMapper {

    public ClassGroupDto toDto(ClassGroup classGroup) {
        return new ClassGroupDto(
                classGroup.getId(),
                classGroup.getName()
        );
    }
}
