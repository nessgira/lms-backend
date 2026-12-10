package be.winx.lms_backend.codelab.api;

import be.winx.lms_backend.codelab.api.dto.CodelabDto;
import be.winx.lms_backend.codelab.domain.Codelab;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CodelabMapper {
    public CodelabDto toDto(Codelab codelab) {
        return new CodelabDto(codelab.getId(), codelab.getName(), codelab.getDescription(), codelab.getUrl());
    }

    public List<CodelabDto> toDto (List<Codelab> codelabs) {
        return codelabs.stream().map(this::toDto).toList();
    }
}
