package com.hclhostel.day23;

import java.util.UUID;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PrototypeProbe {
    private final UUID id = UUID.randomUUID();

    public UUID id() {
        return id;
    }
}
