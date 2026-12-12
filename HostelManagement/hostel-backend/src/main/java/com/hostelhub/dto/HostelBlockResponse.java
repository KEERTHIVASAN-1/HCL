package com.hostelhub.dto;

import com.hostelhub.entity.HostelBlock;

public record HostelBlockResponse(Long id, String code, String name) {

    public static HostelBlockResponse from(HostelBlock hostelBlock) {
        return new HostelBlockResponse(
                hostelBlock.getId(),
                hostelBlock.getCode(),
                hostelBlock.getName()
        );
    }
}
