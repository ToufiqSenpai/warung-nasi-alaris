package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.menu.CreateMenuDto;
import com.pbo.tugasbesar.dtos.menu.MenuDto;
import com.pbo.tugasbesar.dtos.menu.UpdateMenuDto;
import jakarta.validation.Valid;

import java.util.List;

public interface MenuService {
    MenuDto createMenu(@Valid CreateMenuDto dto);
    List<MenuDto> getAllMenus();
    MenuDto updateMenu(String id, @Valid UpdateMenuDto dto);
    void deleteMenu(String id);
}
