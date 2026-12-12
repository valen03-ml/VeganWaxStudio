package com.veganwaxstudio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.veganwaxstudio.service.ProductoService;
import com.veganwaxstudio.service.CategoriaProductoService;

// Controlador web encargado de mostrar y preparar los datos de la gestión de productos.
@Controller
@RequestMapping("/productos")
public class ProductoWebController {

    // Servicios que permiten consultar productos y categorías.
    private final ProductoService productoService;
    private final CategoriaProductoService categoriaProductoService;

    // Constructor para inyectar los servicios necesarios.
    public ProductoWebController(
            ProductoService productoService,
            CategoriaProductoService categoriaProductoService) {
        this.productoService = productoService;
        this.categoriaProductoService = categoriaProductoService;
    }

    // Muestra la pantalla con los productos y las categorías registradas.
    @GetMapping
    public String mostrarProductos(Model model) {

        // Recupera todos los productos, incluidos los activos y los inactivos.
        model.addAttribute("productos", productoService.consultarTodos());

        // Recupera todas las categorías para mostrarlas en la pantalla.
        model.addAttribute("categorias", categoriaProductoService.consultarTodas());

        // Devuelve la plantilla HTML de gestión de productos.
        return "productos";
    }
}
