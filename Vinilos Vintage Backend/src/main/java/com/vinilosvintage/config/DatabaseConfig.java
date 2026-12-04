package com.vinilosvintage.config;

import com.vinilosvintage.entity.*;
import com.vinilosvintage.repository.*;
import org.springframework.context.annotation.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import java.nio.charset.StandardCharsets;

@Configuration

public class DatabaseConfig implements WebMvcConfigurer {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    public void addCorsMappings(CorsRegistry r) {
        r.addMapping("/api/**").allowedOrigins("http://localhost:5173").allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS").allowedHeaders("*").allowCredentials(true);
    }

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new org.springframework.web.servlet.HandlerInterceptor() {
            public boolean preHandle(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler) {
                var session = request.getSession(false);
                if (session != null && session.getAttribute("usuarioId") instanceof Long id) {
                    var usuario = usuarios.findById(id);
                    if (usuario.isEmpty()) session.invalidate();
                    else session.setAttribute("rol", usuario.get().getRol());
                }
                return true;
            }
        }).addPathPatterns("/api/**");
    }

    private final UsuarioRepository usuarios;
    public DatabaseConfig(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Bean
    io.swagger.v3.oas.models.OpenAPI openAPI() {
        return new io.swagger.v3.oas.models.OpenAPI().info(new io.swagger.v3.oas.models.info.Info().title("Vinilos Vintage").version("1.0"));
    }

    @Bean
    CommandLineRunner datos(ProductoRepository p, CategoriaRepository c, GeneroRepository g, ArtistaRepository a, UsuarioRepository u, MetodoPagoRepository m, ResenaRepository resenas, PasswordEncoder enc) {
        return args -> {
            if (u.count() == 0) {
                for (String rol : List.of("ADMIN", "VENDEDOR")) {
                    Usuario x = new Usuario();
                    x.setNombre(rol);
                    x.setRol(rol);
                    x.setCorreo(rol.toLowerCase() + "@vinilosvintage.cl");
                    x.setClave(enc.encode(rol.equals("ADMIN") ? "admin123" : "vendedor123"));
                    u.save(x);
                }
            }
            if (m.count() == 0) {
                for (String nombre : List.of("Débito", "Crédito")) {
                    MetodoPago x = new MetodoPago();
                    x.setNombre(nombre);
                    m.save(x);
                }
            }
            if (p.count() == 0 && c.count() == 0) {
                Map<String, Categoria> cs = new HashMap<>();
                for (Categoria x : c.findAll()) cs.put(x.getNombre(), x);
                for (String nombre : List.of("Vinilo", "CD", "Casete")) if (!cs.containsKey(nombre)) {
                    Categoria x = new Categoria();
                    x.setNombre(nombre);
                    cs.put(nombre, c.save(x));
                }
                Map<String, Artista> as = new HashMap<>();
                for (Artista x : a.findAll()) as.put(x.getNombre(), x);
                Map<String, Genero> gs = new HashMap<>();
                for (Genero x : g.findAll()) gs.put(x.getNombre(), x);
                try (var in = new org.springframework.core.io.ClassPathResource("catalogo.txt").getInputStream(); var scanner = new Scanner(in, StandardCharsets.UTF_8)) {
                    int i = 0;
                    while (scanner.hasNextLine()) {
                        String[] v = scanner.nextLine().split("\\|");
                        i++;
                        Artista ar = as.computeIfAbsent(v[0], k -> {
                            Artista x = new Artista();
                            x.setNombre(k);
                            return a.save(x);
                        });
                        Genero ge = gs.computeIfAbsent(v[3], k -> {
                            Genero x = new Genero();
                            x.setNombre(k);
                            return g.save(x);
                        });
                        for (String formato : List.of("Vinilo", "CD", "Casete")) {
                            Producto x = new Producto();
                            x.setTitulo(v[1]);
                            x.setAnio(Integer.valueOf(v[2]));
                            x.setArtista(ar);
                            x.setGenero(ge);
                            x.setCategoria(cs.get(formato));
                            String imagen = "album-" + i;
                            String imagenFormato = imagen + "-" + formato.toLowerCase(Locale.ROOT) + ".svg";
                            if (new org.springframework.core.io.ClassPathResource(
                                    "static/imagenes/" + imagenFormato).exists()) {
                                x.setImagen("/imagenes/" + imagenFormato);
                            } else {
                                x.setImagen("/imagenes/" + imagen + ".svg");
                            }
                            x.setPrecio(formato.equals("Vinilo") ? 34990 : formato.equals("CD") ? 12990 : 9990);
                            x.setStock(10);
                            p.save(x);
                        }
                    }
                }
            }
            boolean iniciarPoleras = c.findAll().stream().noneMatch(x -> "Polera".equals(x.getNombre()));
            Categoria polera = c.findAll().stream().filter(x -> "Polera".equals(x.getNombre())).findFirst().orElseGet(() -> {
                Categoria x = new Categoria();
                x.setNombre("Polera");
                return c.save(x);
            });
            Map<String, Artista> bandas = new HashMap<>();
            for (Artista x : a.findAll()) bandas.put(x.getNombre(), x);
            Map<String, Genero> generos = new HashMap<>();
            for (Genero x : g.findAll()) generos.put(x.getNombre(), x);
            Set<String> existentes = new HashSet<>();
            for (Producto x : p.findAll()) if (x.getCategoria() != null && "Polera".equals(x.getCategoria().getNombre())) existentes.add(x.getTitulo());
            if (iniciarPoleras) try (var in = new org.springframework.core.io.ClassPathResource("poleras.txt").getInputStream(); var scanner = new Scanner(in, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String[] v = scanner.nextLine().split("\\|");
                    Artista ar = bandas.computeIfAbsent(v[0], k -> {
                        Artista x = new Artista();
                        x.setNombre(k);
                        return a.save(x);
                    });
                    Genero ge = generos.computeIfAbsent(v[1], k -> {
                        Genero x = new Genero();
                        x.setNombre(k);
                        return g.save(x);
                    });
                    for (String talla : List.of("S", "M", "L", "XL")) {
                        String titulo = "Polera " + v[0] + " - " + talla;
                        if (!existentes.add(titulo)) continue;
                        Producto x = new Producto();
                        x.setTitulo(titulo);
                        x.setArtista(ar);
                        x.setGenero(ge);
                        x.setCategoria(polera);
                        x.setImagen("/imagenes/" + v[2] + ".svg");
                        x.setPrecio(15990);
                        x.setStock(8);
                        p.save(x);
                    }
                }
            }
            // Rutas locales del frontend. No se modifican precios, stock ni identificadores existentes.
            Map<String, String> rutas = new HashMap<>();
            try (var in = new org.springframework.core.io.ClassPathResource("imagenes-productos.txt").getInputStream();
                 var scanner = new Scanner(in, StandardCharsets.UTF_8)) {
                while (scanner.hasNextLine()) {
                    String[] v = scanner.nextLine().split("\\|", 4);
                    rutas.put((v[0] + "|" + v[1] + "|" + v[2]).toLowerCase(Locale.ROOT), v[3]);
                }
            }
            java.nio.file.Path marcaImagenes = java.nio.file.Path.of("data", "imagenes-catalogo-v1.seed");
            if (!java.nio.file.Files.exists(marcaImagenes)) {
                for (Producto producto : p.findAll()) {
                    if (producto.getArtista() == null || producto.getCategoria() == null) continue;
                    String categoria = producto.getCategoria().getNombre();
                    String titulo = producto.getTitulo();
                    if ("Polera".equals(categoria)) titulo = titulo.replaceFirst("(?i) - (S|M|L|XL)$", "");
                    String ruta = rutas.get((producto.getArtista().getNombre() + "|" + titulo + "|" + categoria).toLowerCase(Locale.ROOT));
                    if (ruta != null && !ruta.equals(producto.getImagen())) {
                        producto.setImagen(ruta);
                        p.save(producto);
                    }
                }
                Artista linkin = bandas.get("Linkin Park");
                Genero genero = generos.get("Rock alternativo");
                if (linkin != null && genero != null) {
                    for (String diseno : List.of("Meteora", "Minutes to Midnight")) {
                        for (String color : List.of("Negra", "Blanca")) {
                            String nombre = "Polera Linkin Park - " + diseno + " - " + color;
                            for (String talla : List.of("S", "M", "L", "XL")) {
                                String titulo = nombre + " - " + talla;
                                if (!existentes.add(titulo)) continue;
                                Producto producto = new Producto();
                                producto.setTitulo(titulo);
                                producto.setArtista(linkin);
                                producto.setCategoria(polera);
                                producto.setGenero(genero);
                                producto.setPrecio(15990);
                                producto.setStock(8);
                                producto.setImagen(rutas.get(("Linkin Park|" + nombre + "|Polera").toLowerCase(Locale.ROOT)));
                                p.save(producto);
                            }
                        }
                    }
                }
                java.nio.file.Files.createDirectories(marcaImagenes.getParent());
                java.nio.file.Files.writeString(marcaImagenes, "v1");
            }
            String[][] demos = {
                {
                    "Maximiliano Osores", "Polera Linkin Park - M", "Polera", "5", "Me gusta mucho cómo me queda la polera de Linkin Park. Excelente calidad y diseño."
                }, {
                    "Valentina Palominos", "In Utero", "Vinilo", "5", "Excelente sonido y presentación. Muy conforme con mi compra."
                }, {
                    "Enzo Rivera", "Polera Metallica - M", "Polera", "5", "Muy buena calidad de la tela y excelente estampado."
                }, {
                    "Lucas Lincoqueo", "Hybrid Theory", "CD", "5", "Me encantó el disco, totalmente recomendado."
                }, {
                    "Kevin Salas", "Paranoid", "Vinilo", "5", "Un clásico del metal. Excelente sonido."
                }, {
                    "Catalina Silva", "Polera Guns N' Roses - M", "Polera", "5", "Muy bonita polera, cómoda y de buena calidad."
                }, {
                    "Diego Morales", "Dirt", "Casete", "4", "Buen producto, me gustó mucho su presentación."
                }, {
                    "Nicolás Herrera", "Back in Black", "Vinilo", "3", "Buen disco, aunque esperaba una mejor presentación."
                }
            };
            for (int j = 0; j<demos.length; j++) {
                String[] d = demos[j];
                String codigo = "demo-" + (j + 1);
                if (resenas.existsByCodigoDemo(codigo)) {
                    if (j >= 1 && j <= 4) {
                        resenas.findByCodigoDemo(codigo).ifPresent(r -> {
                            if (!d[0].equals(r.getNombre())) {
                                r.setNombre(d[0]);
                                resenas.save(r);
                            }
                        });
                    }
                    continue;
                }
                Producto producto = p.findAll().stream().filter(x -> d[1].equals(x.getTitulo()) && d[2].equals(x.getCategoria().getNombre())).findFirst().orElse(null);
                if (producto == null) continue;
                Resena r = new Resena();
                r.setCodigoDemo(codigo);
                r.setNombre(d[0]);
                r.setProducto(producto);
                r.setCalificacion(Integer.valueOf(d[3]));
                r.setComentario(d[4]);
                r.setFecha(java.time.LocalDateTime.now());
                r.setFotoPerfil("/imagenes/perfiles/" + (j == 0 ? "maximiliano.jpg" : "avatar-" + (j + 1) + ".svg"));
                resenas.save(r);
            }
        };
    }

}
