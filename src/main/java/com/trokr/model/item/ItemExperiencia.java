package com.trokr.model.item;

import com.trokr.model.Item;
import com.trokr.model.NivelExperiencia;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@DiscriminatorValue("EXPERIENCIA")
public class ItemExperiencia extends Item {

    @Enumerated(EnumType.STRING)
    private NivelExperiencia nivel;

}