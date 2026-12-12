package com.hostelhub.dto;

import com.hostelhub.entity.HostelBlock;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HostelBlockRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 100) String name
) {

    public HostelBlock toEntity() {
        HostelBlock hostelBlock = new HostelBlock();
        hostelBlock.setCode(code);
        hostelBlock.setName(name);
        return hostelBlock;
    }
}
