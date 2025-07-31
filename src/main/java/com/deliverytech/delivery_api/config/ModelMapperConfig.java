package com.deliverytech.delivery_api.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        
        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT) 
                .setPropertyCondition(context ->
                        !context.getSourceType().equals(org.hibernate.collection.spi.PersistentBag.class));

        return modelMapper;
    }
}  