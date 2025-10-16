package com.pbo.tugasbesar.mappers;

import com.pbo.tugasbesar.dtos.menu.CreateMenuDto;
import com.pbo.tugasbesar.dtos.menu.MenuDto;
import com.pbo.tugasbesar.entities.Menu;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MenuMapper {
    Menu createMenuDtoToMenu(CreateMenuDto createMenuDto);
    MenuDto menuToMenuDto(Menu menu);
    List<MenuDto> menusToMenuDtos(List<Menu> menus);
}
