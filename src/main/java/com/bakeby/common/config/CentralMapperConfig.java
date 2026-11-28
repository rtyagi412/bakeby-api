package com.bakeby.common.config;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * Shared MapStruct settings for every mapper in every module. Use it as {@code @Mapper(config =
 * CentralMapperConfig.class)}.
 *
 * <ul>
 *   <li>mappers are Spring beans with constructor injection
 *   <li>an unmapped target property fails the build, so a new field is never silently dropped
 *   <li>{@code @MappingTarget} updates skip {@code null} source values (partial updates)
 * </ul>
 */
@MapperConfig(
    componentModel = MappingConstants.ComponentModel.SPRING,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.ERROR,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CentralMapperConfig {}
