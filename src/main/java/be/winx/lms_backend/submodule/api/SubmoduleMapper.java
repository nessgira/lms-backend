package be.winx.lms_backend.submodule.api;

import be.winx.lms_backend.submodule.api.dto.SubmoduleDto;
import be.winx.lms_backend.submodule.domain.Submodule;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SubmoduleMapper {

    public SubmoduleDto toDto(Submodule submodule) {
        return new SubmoduleDto(submodule.getId(), submodule.getName());
    }

    public List<SubmoduleDto> toDto(List<Submodule> submodules) {
        return submodules.stream().map(this::toDto).toList();
    }
}
