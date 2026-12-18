package com.veganwaxstudio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.veganwaxstudio.service.MaterialService;
import com.veganwaxstudio.service.CategoriaInsumoService;
import com.veganwaxstudio.service.ProveedorService;
import com.veganwaxstudio.service.UnidadMedidaService;

// Controlador web encargado de mostrar y preparar los datos de la pantalla de materiales.
@Controller
@RequestMapping("/materiales")
public class MaterialWebController {

    private final MaterialService materialService;
    private final CategoriaInsumoService categoriaInsumoService;
    private final ProveedorService proveedorService;
    private final UnidadMedidaService unidadMedidaService;

    // Constructor para inyectar los servicios necesarios.
    public MaterialWebController(
            MaterialService materialService,
            CategoriaInsumoService categoriaInsumoService,
            ProveedorService proveedorService,
            UnidadMedidaService unidadMedidaService) {

        this.materialService = materialService;
        this.categoriaInsumoService = categoriaInsumoService;
        this.proveedorService = proveedorService;
        this.unidadMedidaService = unidadMedidaService;
    }

    // Muestra la pantalla con los materiales y los datos necesarios para sus formularios.
    @GetMapping
    public String mostrarMateriales(Model model) {

        // Recupera todos los materiales, incluidos los activos y los inactivos.
        model.addAttribute("materiales", materialService.consultarTodos());

        // Recupera todas las categorías de insumos.
        model.addAttribute("categorias", categoriaInsumoService.consultarTodas());

        // Recupera todos los proveedores.
        model.addAttribute("proveedores", proveedorService.consultarTodos());

        // Recupera todas las unidades de medida.
        model.addAttribute("unidadesMedida", unidadMedidaService.consultarTodas());

        return "materiales";
    }
}