package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.menu.CreateMenuDto;
import com.pbo.tugasbesar.dtos.menu.MenuDto;
import com.pbo.tugasbesar.dtos.menu.UpdateMenuDto;
import com.pbo.tugasbesar.entities.Menu;
import com.pbo.tugasbesar.enums.MenuCategory;
import com.pbo.tugasbesar.mappers.MenuMapper;
import com.pbo.tugasbesar.repositories.MenuRepository;
import com.pbo.tugasbesar.repositories.specifications.MenuSpecification;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class MenuServiceImpl implements MenuService {
    // Dependencies
    private final MenuRepository menuRepository;
    private final MenuMapper menuMapper;

    public MenuServiceImpl(MenuRepository menuRepository, MenuMapper menuMapper) {
        this.menuRepository = menuRepository;
        this.menuMapper = menuMapper;
    }

    @Override
    public MenuDto createMenu(CreateMenuDto dto) {
        Menu menu = menuMapper.createMenuDtoToMenu(dto);
        Menu savedMenu = menuRepository.save(menu);

        return menuMapper.menuToMenuDto(savedMenu);
    }

    @Override
    public List<MenuDto> getAllMenus() {
        List<Menu> menus = menuRepository.findAll(MenuSpecification.isNotDeleted());

        return menuMapper.menusToMenuDtos(menus);
    }

    @Override
    public MenuDto updateMenu(String id, UpdateMenuDto dto) {
        Menu existingMenu = menuRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Menu not found with id: " + id));

        // Update fields
        if (dto.getName() != null) {
            existingMenu.setName(dto.getName());
        }

        if (dto.getCategory() != null) {
            existingMenu.setCategory(MenuCategory.valueOf(dto.getCategory()));
        }

        if (dto.getPrice() != null) {
            existingMenu.setPrice(dto.getPrice());
        }

        if (dto.getStock() != null) {
            existingMenu.setStock(dto.getStock());
        }

        if (dto.getAvailable() != null) {
            existingMenu.setAvailable(dto.getAvailable());
        }

        Menu updatedMenu = menuRepository.save(existingMenu);
        return menuMapper.menuToMenuDto(updatedMenu);
    }

    @Override
    public void deleteMenu(String id) {
        menuRepository.deleteById(id);
    }
}
