package bot;

// ============================================================
//  LogicaBot.java  ->  LA LOGICA DE TU BOT (ESTE SI ES TUYO)
//
//  Por ahora es un ECO: responde exactamente lo mismo que le
//  escribas. Sirve para comprobar que tu bot ya quedo conectado
//  y respondiendo en Telegram.
//
//  Mas adelante, este metodo responder() es donde va la logica
//  de tu integradora: pedirle los datos a tu API con ClienteApi
//  y armar la respuesta.
// ============================================================

public class LogicaBot {

    // ClienteApi ya viene listo para cuando tu API exista:
    // con el vas a pedir datos (get) y a crear (post).
    private final ClienteApi api = new ClienteApi();
    String[] nombres = new String[30];
    double[] precios = new double[30];
    int[] stock = new int[30];
    int cantProd = 0;

    int estado = 0;
    boolean apagado = false;

    String nomProd = "";
    double precProd = 0;
    int idxVenta = -1;

    public String responder(String mensaje) {
        if (mensaje == null) {
            return "";
        }

        String texto = mensaje.trim();
        String min = texto.toLowerCase();

        if (min.equals("cancelar")) {
            estado = 0;
            nomProd = "";
            precProd = 0;
            idxVenta = -1;
            if (apagado) {
                return "Escribe hola para activar el bot.";
            }
            return "Operacion cancelada." + verMenu();
        }

        if (apagado) {
            if (min.equals("hola")) {
                apagado = false;
                estado = 0;
                return verMenu();
            }
            return "";
        }

        if (min.equals("hola") || min.equals("menu")) {
            estado = 0;
            return verMenu();
        }

        if (estado == 0) {
            return switch (texto) {
                case "1" -> {
                    if (cantProd >= 30) {
                        yield "Ya no caben mas productos, el inventario esta lleno (30)." + verMenu();
                    }
                    estado = 1;
                    yield "Escribe el nombre del producto:";
                }
                case "2" -> verInventario();
                case "3" -> {
                    estado = 4;
                    yield "Escribe el nombre del producto a buscar:";
                }
                case "4" -> {
                    if (cantProd == 0) {
                        yield "El inventario esta vacio." + verMenu();
                    }
                    estado = 5;
                    yield "Escribe el nombre del producto a vender:";
                }
                case "5" -> verReporte();
                case "6" -> {
                    apagado = true;
                    estado = 0;
                    yield "Adios. Escribe hola cuando quieras volver.";
                }
                default -> "Opcion no valida." + verMenu();
            };
        }

        if (estado == 1) {
            if (texto.isEmpty()) {
                return "El nombre no puede estar vacio. Escribelo de nuevo:";
            }
            nomProd = texto;
            estado = 2;
            return "Escribe el precio:";
        }

        if (estado == 2) {
            double precVal = 0;
            try {
                precVal = Double.parseDouble(texto.replace(",", "."));
            } catch (Exception e) {
                return "Precio no valido. Escribe un numero mayor que 0:";
            }
            if (precVal <= 0) {
                return "El precio debe ser mayor que 0. Intenta de nuevo:";
            }
            precProd = precVal;
            estado = 3;
            return "Escribe la existencia:";
        }

        if (estado == 3) {
            int stockVal = 0;
            try {
                stockVal = Integer.parseInt(texto);
            } catch (Exception e) {
                return "Existencia no valida. Escribe un numero entero:";
            }
            if (stockVal < 0) {
                return "La existencia no puede ser negativa. Intenta de nuevo:";
            }

            nombres[cantProd] = nomProd;
            precios[cantProd] = precProd;
            stock[cantProd] = stockVal;
            cantProd = cantProd + 1;

            String guardado = "Producto guardado: "
                    + "Nombre: " + nomProd + " "
                    + "Precio: $" + precProd + " "
                    + "Existencia: " + stockVal;
            nomProd = "";
            precProd = 0;
            estado = 0;
            return guardado + " " + verMenu();
        }

        if (estado == 4) {
            int pos = buscarProducto(texto);
            estado = 0;
            if (pos == -1) {
                return "Ese producto no esta registrado. " + verMenu();
            }
            String detalle = "Producto encontrado: "
                    + "Nombre: " + nombres[pos] + " "
                    + "Precio: $" + precios[pos] + " "
                    + "Existencia: " + stock[pos];
            return detalle + " " + verMenu();
        }

        if (estado == 5) {
            int pos = buscarProducto(texto);
            if (pos == -1) {
                estado = 0;
                return "El producto no existe." + verMenu();
            }
            idxVenta = pos;
            estado = 6;
            return "Cuantas piezas se venden? (Disponibles: " + stock[pos] + ")";
        }

        if (estado == 6) {
            int cantVenta = 0;
            try {
                cantVenta = Integer.parseInt(texto);
            } catch (Exception e) {
                return "Cantidad no valida. Escribe un numero entero:";
            }
            if (cantVenta <= 0) {
                return "La cantidad debe ser mayor que 0. Intenta de nuevo:";
            }
            if (cantVenta > stock[idxVenta]) {
                int disp = stock[idxVenta];
                idxVenta = -1;
                estado = 0;
                return "No alcanza, solo quedan " + disp + " piezas." + verMenu();
            }

            stock[idxVenta] = stock[idxVenta] - cantVenta;
            String prodVend = nombres[idxVenta];
            int restan = stock[idxVenta];
            idxVenta = -1;
            estado = 0;
            String venta = "Venta realizada:"
                    + "Producto: " + prodVend + " "
                    + "Vendidos: " + cantVenta + " "
                    + "Existencia restante: " + restan;
            return venta + " " + verMenu();
        }

        return verMenu();
    }

    String verMenu() {
        return """
                === MENU ===
                1. Agregar producto
                2. Mostrar inventario
                3. Buscar producto
                4. Vender
                5. Reporte
                6. Salir
                (Escribe 'cancelar' para volver al menu)""";
    }

    String verInventario() {
        if (cantProd == 0) {
            return "El inventario esta vacio." + verMenu();
        }
        String lista = "=== INVENTARIO ===";
        for (int i = 0; i < cantProd; i++) {
            lista = lista + (i + 1) + ". " + nombres[i]
                    + " | Precio: $" + precios[i]
                    + " | Existencia: " + stock[i] + " ";
        }
        return lista + " " + verMenu();
    }

    int buscarProducto(String nomBuscado) {
        for (int i = 0; i < cantProd; i++) {
            if (nombres[i].equalsIgnoreCase(nomBuscado)) {
                return i;
            }
        }
        return -1;
    }

    String verReporte() {
        if (cantProd == 0) {
            return "El inventario esta vacio." + verMenu();
        }
        double valTotal = 0;
        int idxCaro = 0;
        for (int i = 0; i < cantProd; i++) {
            valTotal = valTotal + (precios[i] * stock[i]);
            if (precios[i] > precios[idxCaro]) {
                idxCaro = i;
            }
        }
        String reporte = "=== REPORTE ==="
                + "Valor total del inventario: $" + valTotal + " "
                + "Producto mas caro: " + nombres[idxCaro] + " ($" + precios[idxCaro] + ")";
        return reporte + " " + verMenu();
    }
}


