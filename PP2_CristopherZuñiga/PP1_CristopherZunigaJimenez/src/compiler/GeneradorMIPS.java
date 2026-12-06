package compiler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GeneradorMIPS {
    private enum TipoInstruccion {
        VACIA,
        DECLARACION,
        INICIO_FUNCION,
        FIN_FUNCION,
        PARAMETRO_ENTRADA,
        PARAMETRO_SALIDA,
        ASIGNACION,
        ETIQUETA,
        SALTO,
        SALTO_CONDICIONAL,
        LECTURA,
        ESCRITURA,
        RETORNO,
        LLAMADA,
        DETENER,
        DESCONOCIDA
    }

    private final List<String> codigoIntermedio;
    private final List<String> datos = new ArrayList<>();
    private final List<String> instrucciones = new ArrayList<>();
    private final Map<String, Declaracion> globales = new LinkedHashMap<>();
    private final Map<String, Declaracion> temporalesGlobales = new LinkedHashMap<>();
    private final Map<String, Funcion> funciones = new LinkedHashMap<>();
    private final Map<String, String> etiquetasGlobales = new LinkedHashMap<>();
    private final Map<String, String> etiquetasSaltos = new LinkedHashMap<>();
    private final Map<String, String> constantesFlotantes = new LinkedHashMap<>();
    private final Map<String, String> constantesCadenas = new LinkedHashMap<>();
    private final List<String> argumentosPendientes = new ArrayList<>();
    private int contadorModulos;
    private int contadorPotencias;
    private int contadorDivisiones;
    private int contadorComparacionesFlotantes;
    private int contadorInicializacionesArreglos;

    private static final class Declaracion {
        final String nombre;
        final String tipo;
        final Integer capacidad;

        Declaracion(String nombre, String tipo, Integer capacidad) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.capacidad = capacidad;
        }
    }

    private static final class Funcion {
        final String nombre;
        final String tipoRetorno;
        final List<Declaracion> parametros = new ArrayList<>();
        final Map<String, Declaracion> locales = new LinkedHashMap<>();
        final Map<String, Declaracion> temporales = new LinkedHashMap<>();
        final Map<String, Integer> desplazamientos = new LinkedHashMap<>();
        int espacioLocales;
        int tamanoMarco;
        int espacioArgumentos;

        Funcion(String nombre, String tipoRetorno) {
            this.nombre = nombre;
            this.tipoRetorno = tipoRetorno;
        }
    }

    // ==================== Flujo general de generación ====================

    private GeneradorMIPS(List<String> codigoIntermedio) {
        this.codigoIntermedio = List.copyOf(codigoIntermedio);
    }

    public static List<String> generar(List<String> codigoIntermedio) {
        GeneradorMIPS generador = new GeneradorMIPS(codigoIntermedio);
        generador.registrarDeclaraciones();
        generador.registrarTemporales();
        generador.calcularEspacioLocales();
        generador.calcularEspacioParametros();
        generador.generarDatosGlobales();
        generador.generarTexto();
        List<String> salida = new ArrayList<>(generador.datos);
        salida.addAll(generador.instrucciones);
        return List.copyOf(salida);
    }

    

    private void generarTexto() {
        instrucciones.add("");
        instrucciones.add(".text");
        instrucciones.add(".globl main");
        instrucciones.add("");
        instrucciones.add("main:");

        boolean dentroDeFuncion = false;
        for (String instruccion : codigoIntermedio) {
            TipoInstruccion tipo = clasificarInstruccion(instruccion);
            if (tipo == TipoInstruccion.INICIO_FUNCION) {
                dentroDeFuncion = true;
            } else if (tipo == TipoInstruccion.FIN_FUNCION) {
                dentroDeFuncion = false;
            } else if (!dentroDeFuncion) {
                generarInstruccionEntera(instruccion, null);
            }
        }

        instrucciones.add("jal " + etiquetaSalto("funcion_principal"));
        instrucciones.add("nop");
        instrucciones.add("li $v0, 10");
        instrucciones.add("syscall");

        Funcion funcionActual = null;
        for (String instruccion : codigoIntermedio) {
            TipoInstruccion tipo = clasificarInstruccion(instruccion);
            if (tipo == TipoInstruccion.INICIO_FUNCION) {
                String nombre = instruccion.trim().split("#", 4)[2];
                funcionActual = funciones.get(nombre);
                if (!nombre.equals("principal") && !esTipoEscalarSoportado(funcionActual.tipoRetorno)) {
                    throw new UnsupportedOperationException(
                            "Tipo de retorno inválido en el código intermedio: " + funcionActual.tipoRetorno);
                }
                instrucciones.add("");
                instrucciones.add(etiquetaSalto("funcion_" + nombre) + ":");
                generarEntradaFuncion(funcionActual);
            } else if (tipo == TipoInstruccion.FIN_FUNCION) {
                instrucciones.add("");
                instrucciones.add(etiquetaSalto("fin_funcion_" + funcionActual.nombre) + ":");
                generarSalidaFuncion(funcionActual);
                funcionActual = null;
            } else if (funcionActual != null) {
                generarInstruccionEntera(instruccion, funcionActual);
            }
        }
    }

    /** Traduce sentencias y dirige las operaciones según el tipo de su resultado. */
    private void generarInstruccionEntera(String instruccion, Funcion funcion) {
        String linea = instruccion.trim();
        switch (clasificarInstruccion(linea)) {
            case VACIA:
                break;
            case DECLARACION:
                Declaracion declaracion = leerDeclaracion(linea);
                if (declaracion.capacidad != null) {
                    if (!declaracion.tipo.equals("int") && !declaracion.tipo.equals("float")) {
                        throw new UnsupportedOperationException("Tipo de arreglo inválido en el código intermedio: " + linea);
                    }
                    inicializarArreglo(declaracion, funcion);
                    break;
                }
                if (!esTipoEscalarSoportado(declaracion.tipo)) {
                    throw new UnsupportedOperationException(
                            "Tipo de declaración inválido en el código intermedio: " + linea);
                }
                if (declaracion.tipo.equals("string") && funcion != null) {
                    cargarEntero("\"\"", "$t0", funcion);
                    guardarEntero(declaracion.nombre, "$t0", funcion);
                }
                break;
            case ASIGNACION:
                String[] partes = linea.split(" = ", 2);
                String[] operacion = separarOperacion(partes[1]);
                if (tipoDeValor(partes[0], funcion).equals("float")) {
                    if (partes[1].startsWith("call ")) {
                        generarLlamada(partes[1], funcion);
                        guardarFlotante(partes[0], "$f0", funcion);
                    } else if (operacion.length == 3) {
                        generarOperacionFlotante(operacion[0], operacion[1], operacion[2], funcion);
                        guardarFlotante(partes[0], "$f2", funcion);
                    } else {
                        cargarFlotante(partes[1], "$f0", funcion);
                        guardarFlotante(partes[0], "$f0", funcion);
                    }
                } else if (partes[1].startsWith("call ")) {
                    generarLlamada(partes[1], funcion);
                    guardarEntero(partes[0], "$v0", funcion);
                } else if (partes[1].startsWith("Σ ")) {
                    generarOperacionLogica(partes[1].substring(2).trim(), "Σ", null, funcion);
                    guardarEntero(partes[0], "$t2", funcion);
                } else if (operacion.length == 3) {
                    switch (operacion[1]) {
                        case "<": case "<=": case ">": case ">=": case "==": case "!=":
                            generarComparacion(operacion[0], operacion[1], operacion[2], funcion);
                            break;
                        case "λ": case "θ":
                            generarOperacionLogica(operacion[0], operacion[1], operacion[2], funcion);
                            break;
                        case "//":
                            generarOperacionFlotante(operacion[0], operacion[1], operacion[2], funcion);
                            break;
                        default:
                            generarOperacionEntera(operacion[0], operacion[1], operacion[2], funcion);
                            break;
                    }
                    guardarEntero(partes[0], "$t2", funcion);
                } else {
                    cargarEntero(partes[1], "$t0", funcion);
                    guardarEntero(partes[0], "$t0", funcion);
                }
                break;
            case ESCRITURA:
                String valorEscrito = linea.substring(6).trim();
                String tipoEscrito = tipoDeValor(valorEscrito, funcion);
                if (tipoEscrito.equals("float")) {
                    cargarFlotante(valorEscrito, "$f12", funcion);
                    instrucciones.add("li $v0, 2");
                } else {
                    cargarEntero(valorEscrito, "$a0", funcion);
                    instrucciones.add("li $v0, " + (tipoEscrito.equals("string") ? 4 : 1));
                }
                instrucciones.add("syscall");
                instrucciones.add("li $a0, 10");
                instrucciones.add("li $v0, 11");
                instrucciones.add("syscall");
                break;
            case LECTURA:
                generarLectura(linea.substring(5).trim(), funcion);
                break;
            case ETIQUETA:
                instrucciones.add("");
                instrucciones.add(etiquetaSalto(linea.substring(0, linea.length() - 1)) + ":");
                break;
            case SALTO:
                instrucciones.add("j " + etiquetaSalto(linea.substring(5).trim()));
                instrucciones.add("nop");
                break;
            case SALTO_CONDICIONAL:
                generarSaltoCondicional(linea, funcion);
                break;
            case DETENER:
                instrucciones.add("li $v0, 10");
                instrucciones.add("syscall");
                break;
            case PARAMETRO_ENTRADA:
                Declaracion parametro = leerParametroEntrada(linea);
                if (!esTipoEscalarSoportado(parametro.tipo)) {
                    throw new UnsupportedOperationException("Tipo de parámetro inválido en el código intermedio: " + parametro.tipo);
                }
                break;
            case PARAMETRO_SALIDA:
                String[] argumento = linea.split("#", 4)[3].split("\\s+", 2);
                if (!esTipoEscalarSoportado(argumento[0])) {
                    throw new UnsupportedOperationException("Tipo de argumento inválido en el código intermedio: " + argumento[0]);
                }
                argumentosPendientes.add(argumento[1]);
                break;
            case LLAMADA:
                generarLlamada(linea, funcion);
                break;
            case RETORNO:
                String valorRetorno = linea.substring(7).trim();
                if (funcion.tipoRetorno.equals("float")) {
                    cargarFlotante(valorRetorno, "$f0", funcion);
                } else {
                    cargarEntero(valorRetorno, "$v0", funcion);
                }
                instrucciones.add("j " + etiquetaSalto("fin_funcion_" + funcion.nombre));
                instrucciones.add("nop");
                break;
            default:
                throw new UnsupportedOperationException("Instrucción intermedia desconocida: " + linea);
        }
    }

    // ==================== Lectura del intermedio y registro de tipos ====================

    private TipoInstruccion clasificarInstruccion(String instruccion) {
        String linea = instruccion.trim();
        if (linea.isEmpty()) {
            return TipoInstruccion.VACIA;
        }
        if (linea.startsWith("data#")) {
            return TipoInstruccion.DECLARACION;
        }
        if (linea.startsWith("func#begin#")) {
            return TipoInstruccion.INICIO_FUNCION;
        }
        if (linea.startsWith("func#end#")) {
            return TipoInstruccion.FIN_FUNCION;
        }
        if (linea.startsWith("param#in#")) {
            return TipoInstruccion.PARAMETRO_ENTRADA;
        }
        if (linea.startsWith("param#out#")) {
            return TipoInstruccion.PARAMETRO_SALIDA;
        }
        if (linea.startsWith("if ") || linea.startsWith("ifFalse ")) {
            return TipoInstruccion.SALTO_CONDICIONAL;
        }
        if (linea.startsWith("goto ")) {
            return TipoInstruccion.SALTO;
        }
        if (linea.startsWith("read ")) {
            return TipoInstruccion.LECTURA;
        }
        if (linea.startsWith("write ")) {
            return TipoInstruccion.ESCRITURA;
        }
        if (linea.startsWith("return ")) {
            return TipoInstruccion.RETORNO;
        }
        if (linea.startsWith("call ")) {
            return TipoInstruccion.LLAMADA;
        }
        if (linea.equals("halt")) {
            return TipoInstruccion.DETENER;
        }
        if (linea.contains(" = ")) {
            return TipoInstruccion.ASIGNACION;
        }
        if (linea.endsWith(":")) {
            return TipoInstruccion.ETIQUETA;
        }
        return TipoInstruccion.DESCONOCIDA;
    }

    private void registrarDeclaraciones() {
        Funcion funcionActual = null;

        for (String instruccion : codigoIntermedio) {
            switch (clasificarInstruccion(instruccion)) {
                case INICIO_FUNCION:
                    String[] partes = instruccion.trim().split("#", 4);
                    funcionActual = new Funcion(partes[2], partes[3]);
                    funciones.put(funcionActual.nombre, funcionActual);
                    break;
                case FIN_FUNCION:
                    funcionActual = null;
                    break;
                case PARAMETRO_ENTRADA:
                    if (funcionActual == null) {
                        throw new IllegalArgumentException(
                                "Parámetro de entrada fuera de una función: " + instruccion);
                    }
                    funcionActual.parametros.add(leerParametroEntrada(instruccion));
                    break;
                case DECLARACION:
                    Declaracion declaracion = leerDeclaracion(instruccion);
                    if (funcionActual == null) {
                        globales.put(declaracion.nombre, declaracion);
                    } else {
                        funcionActual.locales.put(declaracion.nombre, declaracion);
                    }
                    break;
                case DESCONOCIDA:
                    throw new IllegalArgumentException(
                            "Instrucción intermedia desconocida: " + instruccion);
                default:
                    break;
            }
        }
    }

    private Declaracion leerDeclaracion(String instruccion) {
        String[] partes = instruccion.trim().split("#", 3);
        String nombre = partes[1];
        String tipo = partes[2];
        Integer capacidad = null;

        int inicioCapacidad = tipo.indexOf('[');
        if (inicioCapacidad >= 0) {
            String tamano = tipo.substring(inicioCapacidad + 1, tipo.length() - 1);
            capacidad = Integer.parseInt(tamano);
            tipo = tipo.substring(0, inicioCapacidad);
        }

        return new Declaracion(nombre, tipo, capacidad);
    }
    

    private Declaracion leerParametroEntrada(String instruccion) {
        String[] partes = instruccion.trim().split("#", 4);
        String nombre = partes[2];
        String tipo = partes[3].split("\\s+", 2)[0];
        return new Declaracion(nombre, tipo, null);
    }

    /** Deduce los tipos de los temporales después de registrar las declaraciones. */
    private void registrarTemporales() {
        Funcion funcionActual = null;
        for (String instruccion : codigoIntermedio) {
            String linea = instruccion.trim();
            switch (clasificarInstruccion(linea)) {
                case INICIO_FUNCION:
                    funcionActual = funciones.get(linea.split("#", 4)[2]);
                    break;
                case FIN_FUNCION:
                    funcionActual = null;
                    break;
                case ASIGNACION:
                    String[] partes = linea.split(" = ", 2);
                    String nombre = partes[0];
                    if (nombre.matches("t[0-9]+")) {
                        String tipo = tipoDeResultado(partes[1], funcionActual);
                        Declaracion temporal = new Declaracion(nombre, tipo, null);
                        if (funcionActual == null) {
                            temporalesGlobales.put(nombre, temporal);
                        } else {
                            funcionActual.temporales.put(nombre, temporal);
                        }
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /** Obtiene el tipo de una operación de tres direcciones, sin ejecutarla. */
    private String tipoDeResultado(String expresion, Funcion funcion) {
        if (expresion.startsWith("call ")) {
            String nombre = expresion.substring(5, expresion.lastIndexOf(',')).trim();
            return funciones.get(nombre).tipoRetorno;
        }
        if (expresion.startsWith("Σ ")) {
            return "bool";
        }
        // Los literales entre comillas pueden contener espacios y operadores.
        String[] operacion = separarOperacion(expresion);
        if (operacion.length == 3) {
            switch (operacion[1]) {
                case "<": case "<=": case ">": case ">=":
                case "==": case "!=": case "λ": case "θ":
                    return "bool";
                case "/":
                    return "float";
                case "//": case "mod": case "pot":
                    return "int";
                case "+": case "-": case "*":
                    // El semántico exige que ambos operandos tengan el mismo tipo.
                    return tipoDeValor(operacion[0], funcion);
                default:
                    throw new IllegalArgumentException("Operación intermedia desconocida: " + expresion);
            }
        }
        return tipoDeValor(expresion, funcion);
    }

    /** Separa una operación sin partir literales como ' ' o cadenas con operadores. */
    private String[] separarOperacion(String expresion) {
        if (expresion.matches("\"[^\"\\r\\n]*\"|'[^'\\r\\n]'")) {
            return new String[0];
        }
        Matcher operacion = Pattern.compile(
                "(.+?)\\s+(<=|>=|==|!=|//|mod|pot|λ|θ|[+*/<>-])\\s+(.+)").matcher(expresion);
        return operacion.matches()
                ? new String[]{operacion.group(1), operacion.group(2), operacion.group(3)}
                : new String[0];
    }

    /** Resuelve literales, variables, parámetros, temporales y elementos de arreglo. */
    private String tipoDeValor(String valor, Funcion funcion) {
        if (valor.startsWith("\"")) {
            return "string";
        }
        if (valor.startsWith("'")) {
            return "char";
        }
        if (valor.equals("true") || valor.equals("false")) {
            return "bool";
        }
        if (valor.matches("-?[0-9]+")) {
            return "int";
        }
        if (valor.matches("-?[0-9]+\\.[0-9]+")) {
            return "float";
        }

        int corchete = valor.indexOf('[');
        String nombre = corchete >= 0 ? valor.substring(0, corchete) : valor;
        Declaracion declaracion = null;
        if (funcion != null) {
            declaracion = funcion.temporales.get(nombre);
            if (declaracion == null) {
                declaracion = funcion.locales.get(nombre);
            }
            if (declaracion == null) {
                for (Declaracion parametro : funcion.parametros) {
                    if (parametro.nombre.equals(nombre)) {
                        declaracion = parametro;
                        break;
                    }
                }
            }
        }
        if (declaracion == null) {
            declaracion = globales.get(nombre);
        }
        if (declaracion == null) {
            declaracion = temporalesGlobales.get(nombre);
        }
        if (declaracion == null) {
            throw new IllegalArgumentException("No se conoce el tipo del valor intermedio: " + valor);
        }
        return corchete < 0 && declaracion.capacidad != null
                ? declaracion.tipo + "[]" : declaracion.tipo;
    }

    private boolean esEnteroOBooleano(String tipo) {
        return tipo.equals("int") || tipo.equals("bool");
    }

    private boolean esTipoEscalarSoportado(String tipo) {
        return esPalabraEntera(tipo) || tipo.equals("float");
    }

    private boolean esPalabraEntera(String tipo) {
        return esEnteroOBooleano(tipo) || tipo.equals("char") || tipo.equals("string");
    }

    // ==================== Memoria global, pila y ubicaciones locales ====================

    /** Reserva globales; una variable string contiene la dirección de su texto. */
    private void generarDatosGlobales() {
        datos.add(".data");
        int numeroGlobal = 0;
        List<Declaracion> variables = new ArrayList<>(globales.values());
        variables.addAll(temporalesGlobales.values());
        for (Declaracion global : variables) {
            if (esTipoEscalarSoportado(global.tipo)) {
                String etiqueta = "global_" + ++numeroGlobal;
                etiquetasGlobales.put(global.nombre, etiqueta);
                if (global.tipo.equals("string")) {
                    datos.add(etiqueta + ": .word " + etiquetaCadena(""));
                } else {
                    datos.add(etiqueta + (global.tipo.equals("float") ? ": .float 0.0" : ": .word 0"));
                }
                if (global.capacidad != null) {
                    int restantes = Math.subtractExact(Math.multiplyExact(global.capacidad, 4), 4);
                    if (restantes > 0) {
                        datos.add(".space " + restantes);
                    }
                }
            }
        }
    }

    private void calcularEspacioLocales() {
        for (Funcion funcion : funciones.values()) {
            for (Declaracion local : funcion.locales.values()) {
                reservarEspacioLocal(funcion, local);
            }
            for (Declaracion temporal : funcion.temporales.values()) {
                reservarEspacioLocal(funcion, temporal);
            }
            int bytes = Math.addExact(funcion.espacioLocales, 8);
            funcion.tamanoMarco = Math.multiplyExact(Math.addExact(bytes, 7) / 8, 8);
        }
    }

    private void reservarEspacioLocal(Funcion funcion, Declaracion variable) {
        int cantidad = variable.capacidad == null ? 1 : variable.capacidad;
        int bytes = Math.multiplyExact(cantidad, 4);
        int siguiente = Math.addExact(funcion.espacioLocales, bytes);
        funcion.desplazamientos.put(variable.nombre, funcion.espacioLocales);
        funcion.espacioLocales = siguiente;
    }

    /** Los argumentos los reserva el llamador, justo por encima del marco del receptor. */
    private void calcularEspacioParametros() {
        for (Funcion funcion : funciones.values()) {
            int bytes = Math.multiplyExact(funcion.parametros.size(), 4);
            funcion.espacioArgumentos = Math.multiplyExact(Math.addExact(bytes, 7) / 8, 8);
            for (int i = 0; i < funcion.parametros.size(); i++) {
                Declaracion parametro = funcion.parametros.get(i);
                int desplazamiento = Math.addExact(funcion.tamanoMarco, Math.multiplyExact(i, 4));
                funcion.desplazamientos.put(parametro.nombre, desplazamiento);
            }
        }
    }

    /** Reserva o devuelve bytes de un marco o del bloque de argumentos. */
    private void ajustarPila(int bytes, boolean reservar) {
        if (bytes > 0) {
            instrucciones.add("li $t9, " + bytes);
            instrucciones.add((reservar ? "subu" : "addu") + " $sp, $sp, $t9");
        }
    }

    /** Accede a una posición relativa a la pila, incluso si supera el inmediato de 16 bits. */
    private void accederLocal(String operacion, String registro, int desplazamiento) {
        accederLocal(operacion, registro, desplazamiento, "$sp");
    }

    private void accederLocal(String operacion, String registro, int desplazamiento, String base) {
        if (desplazamiento <= Short.MAX_VALUE) {
            instrucciones.add(operacion + " " + registro + ", " + desplazamiento + "(" + base + ")");
        } else {
            instrucciones.add("li $t9, " + desplazamiento);
            instrucciones.add("addu $t9, " + base + ", $t9");
            instrucciones.add(operacion + " " + registro + ", 0($t9)");
        }
    }

    // ==================== Funciones y llamadas ====================

    /** Prepara una llamada: reserva su marco y conserva el contexto de quien llamó. */
    private void generarEntradaFuncion(Funcion funcion) {
        ajustarPila(funcion.tamanoMarco, true);
        accederLocal("sw", "$fp", funcion.tamanoMarco - 8);
        accederLocal("sw", "$ra", funcion.tamanoMarco - 4);
        instrucciones.add("move $fp, $sp");
    }

    /** Recupera el contexto anterior, libera el marco y regresa al llamador. */
    private void generarSalidaFuncion(Funcion funcion) {
        instrucciones.add("move $sp, $fp");
        accederLocal("lw", "$ra", funcion.tamanoMarco - 4);
        accederLocal("lw", "$fp", funcion.tamanoMarco - 8);
        ajustarPila(funcion.tamanoMarco, false);
        instrucciones.add("jr $ra");
        instrucciones.add("nop");
    }

    /** Envía argumentos por la pila; el resultado regresa en $v0 o en $f0 para float. */
    private void generarLlamada(String llamada, Funcion llamador) {
        int coma = llamada.lastIndexOf(',');
        String nombre = llamada.substring(5, coma).trim();
        int cantidad = Integer.parseInt(llamada.substring(coma + 1).trim());
        Funcion receptor = funciones.get(nombre);
        if (cantidad != argumentosPendientes.size() || cantidad != receptor.parametros.size()) {
            throw new IllegalArgumentException("Argumentos intermedios inconsistentes para " + nombre);
        }
        ajustarPila(receptor.espacioArgumentos, true);
        for (int i = 0; i < cantidad; i++) {
            if (receptor.parametros.get(i).tipo.equals("float")) {
                cargarFlotante(argumentosPendientes.get(i), "$f0", llamador);
                accederLocal("s.s", "$f0", Math.multiplyExact(i, 4));
            } else {
                cargarEntero(argumentosPendientes.get(i), "$t0", llamador);
                accederLocal("sw", "$t0", Math.multiplyExact(i, 4));
            }
        }
        argumentosPendientes.clear();
        instrucciones.add("jal " + etiquetaSalto("funcion_" + nombre));
        instrucciones.add("nop");
        ajustarPila(receptor.espacioArgumentos, false);
    }

    // ==================== Saltos, etiquetas y condiciones ====================

    /** Traduce if e ifFalse; admite un bool o una comparación directa. */
    private void generarSaltoCondicional(String linea, Funcion funcion) {
        boolean saltarSiFalso = linea.startsWith("ifFalse ");
        int separador = linea.lastIndexOf(" goto ");
        String condicion = linea.substring(saltarSiFalso ? 8 : 3, separador).trim();
        String destino = etiquetaSalto(linea.substring(separador + 6).trim());
        String[] comparacion = separarOperacion(condicion);
        String registro;

        if (comparacion.length == 3) {
            generarComparacion(comparacion[0], comparacion[1], comparacion[2], funcion);
            registro = "$t2";
        } else {
            if (!tipoDeValor(condicion, funcion).equals("bool")) {
                throw new UnsupportedOperationException("La condición intermedia debe ser bool: " + condicion);
            }
            cargarEntero(condicion, "$t0", funcion);
            registro = "$t0";
        }

        instrucciones.add((saltarSiFalso ? "beq " : "bne ")
                + registro + ", $zero, " + destino);
        instrucciones.add("nop");
    }

    /** Conserva las etiquetas del intermedio cuando sus caracteres son válidos en MIPS. */
    private String etiquetaSalto(String nombre) {
        return etiquetasSaltos.computeIfAbsent(nombre, clave ->
                clave.matches("[A-Za-z_][A-Za-z0-9_.]*")
                        ? clave : "mips_etiqueta_" + (etiquetasSaltos.size() + 1));
    }

    /** Compara enteros, o booleanos con == y !=, y deja 0 o 1 en $t2. */
    private void generarComparacion(String izquierda, String operador, String derecha,
                                   Funcion funcion) {
        String tipoIzquierdo = tipoDeValor(izquierda, funcion);
        String tipoDerecho = tipoDeValor(derecha, funcion);
        boolean numericos = (tipoIzquierdo.equals("int") || tipoIzquierdo.equals("float"))
                && (tipoDerecho.equals("int") || tipoDerecho.equals("float"));
        if (numericos && (tipoIzquierdo.equals("float") || tipoDerecho.equals("float"))) {
            generarComparacionFlotante(izquierda, operador, derecha, funcion);
            return;
        }
        boolean enteros = tipoIzquierdo.equals("int") && tipoDerecho.equals("int");
        boolean booleanos = tipoIzquierdo.equals("bool") && tipoDerecho.equals("bool")
                && (operador.equals("==") || operador.equals("!="));
        boolean caracteres = tipoIzquierdo.equals("char") && tipoDerecho.equals("char")
                && (operador.equals("==") || operador.equals("!="));
        if (!enteros && !booleanos && !caracteres) {
            throw new UnsupportedOperationException("Tipos incompatibles en la comparación: "
                    + tipoIzquierdo + " " + operador + " " + tipoDerecho);
        }

        cargarEntero(izquierda, "$t0", funcion);
        cargarEntero(derecha, "$t1", funcion);
        switch (operador) {
            case "<":
                instrucciones.add("slt $t2, $t0, $t1");
                break;
            case ">":
                instrucciones.add("slt $t2, $t1, $t0");
                break;
            case "<=":
                instrucciones.add("slt $t2, $t1, $t0");
                instrucciones.add("xori $t2, $t2, 1");
                break;
            case ">=":
                instrucciones.add("slt $t2, $t0, $t1");
                instrucciones.add("xori $t2, $t2, 1");
                break;
            case "==":
                instrucciones.add("xor $t2, $t0, $t1");
                instrucciones.add("sltiu $t2, $t2, 1");
                break;
            case "!=":
                instrucciones.add("xor $t2, $t0, $t1");
                instrucciones.add("sltu $t2, $zero, $t2");
                break;
        }
    }

    /** Compara números en precisión simple y deja el bool resultante en $t2. */
    private void generarComparacionFlotante(String izquierda, String operador, String derecha,
                                           Funcion funcion) {
        cargarNumeroFlotante(izquierda, "$f0", funcion);
        cargarNumeroFlotante(derecha, "$f1", funcion);
        switch (operador) {
            case "<":
                instrucciones.add("c.lt.s $f0, $f1");
                break;
            case "<=":
                instrucciones.add("c.le.s $f0, $f1");
                break;
            case ">":
                instrucciones.add("c.lt.s $f1, $f0");
                break;
            case ">=":
                instrucciones.add("c.le.s $f1, $f0");
                break;
            case "==":
            case "!=":
                instrucciones.add("c.eq.s $f0, $f1");
                break;
            default:
                throw new UnsupportedOperationException("Comparador flotante desconocido: " + operador);
        }
        String fin = "mips_comparacion_float_" + ++contadorComparacionesFlotantes + "_fin";
        instrucciones.add("li $t2, 0");
        instrucciones.add((operador.equals("!=") ? "bc1t " : "bc1f ") + fin);
        instrucciones.add("nop");
        instrucciones.add("li $t2, 1");
        instrucciones.add(fin + ":");
    }

    /** Opera con bool normalizados (0 o 1) y deja el resultado en $t2. */
    private void generarOperacionLogica(String izquierda, String operador, String derecha,
                                       Funcion funcion) {
        if (!tipoDeValor(izquierda, funcion).equals("bool")
                || (derecha != null && !tipoDeValor(derecha, funcion).equals("bool"))) {
            throw new UnsupportedOperationException("La operación lógica requiere operandos bool");
        }

        cargarEntero(izquierda, "$t0", funcion);
        if (derecha != null) {
            cargarEntero(derecha, "$t1", funcion);
        }
        switch (operador) {
            case "λ":
                instrucciones.add("and $t2, $t0, $t1");
                break;
            case "θ":
                instrucciones.add("or $t2, $t0, $t1");
                break;
            case "Σ":
                instrucciones.add("xori $t2, $t0, 1");
                break;
            default:
                throw new UnsupportedOperationException("Operador lógico desconocido: " + operador);
        }
    }

    // ==================== Operaciones aritméticas ====================

    /** Calcula una operación entera y deja el resultado en $t2. */
    private void generarOperacionEntera(String izquierda, String operador, String derecha,
                                       Funcion funcion) {
        if (!tipoDeValor(izquierda, funcion).equals("int")
                || !tipoDeValor(derecha, funcion).equals("int")) {
            throw new UnsupportedOperationException("La operación entera requiere dos operandos int");
        }

        if (operador.equals("+")) {
            if (esInmediatoEntero(derecha)) {
                cargarEntero(izquierda, "$t0", funcion);
                instrucciones.add("addi $t2, $t0, " + derecha);
                return;
            }
            if (esInmediatoEntero(izquierda)) {
                cargarEntero(derecha, "$t0", funcion);
                instrucciones.add("addi $t2, $t0, " + izquierda);
                return;
            }
        }

        cargarEntero(izquierda, "$t0", funcion);
        cargarEntero(derecha, "$t1", funcion);
        switch (operador) {
            case "+":
                instrucciones.add("add $t2, $t0, $t1");
                break;
            case "-":
                instrucciones.add("sub $t2, $t0, $t1");
                break;
            case "*":
                instrucciones.add("mul $t2, $t0, $t1");
                break;
            case "mod":
                generarModulo();
                break;
            case "pot":
                generarPotencia();
                break;
            default:
                throw new UnsupportedOperationException("Operador entero inválido: " + operador);
        }
    }

    /** addi admite un literal con signo */
    private boolean esInmediatoEntero(String valor) {
        if (!valor.matches("-?[0-9]+")) {
            return false;
        }
        try {
            Short.parseShort(valor);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Calcula $t0 mod $t1 y deja el residuo en $t2. */
    private void generarModulo() {
        int numero = ++contadorModulos;
        String divisorValido = "mips_mod_" + numero + "_divisor_valido";
        String fin = "mips_mod_" + numero + "_fin";

        instrucciones.add("bne $t1, $zero, " + divisorValido);
        instrucciones.add("nop");
        instrucciones.add("li $v0, 10");
        instrucciones.add("syscall");
        instrucciones.add(divisorValido + ":");
        instrucciones.add("li $t3, -1");
        instrucciones.add("move $t2, $zero");
        instrucciones.add("beq $t1, $t3, " + fin);
        instrucciones.add("nop");
        instrucciones.add("div $t0, $t1");
        instrucciones.add("mfhi $t2");
        instrucciones.add(fin + ":");
    }

    /** Multiplica la base $t0 por sí misma $t1 veces y deja el resultado en $t2. */
    private void generarPotencia() {
        int numero = ++contadorPotencias;
        String inicio = "mips_pot_" + numero + "_inicio";
        String fin = "mips_pot_" + numero + "_fin";

        instrucciones.add("li $t2, 1");
        instrucciones.add(inicio + ":");
        instrucciones.add("beq $t1, $zero, " + fin);
        instrucciones.add("nop");
        instrucciones.add("mul $t2, $t2, $t0");
        instrucciones.add("addi $t1, $t1, -1");
        instrucciones.add("j " + inicio);
        instrucciones.add("nop");
        instrucciones.add(fin + ":");
    }

    /** Usa $f0 y $f1; devuelve float en $f2 o, para //, int en $t2. */
    private void generarOperacionFlotante(String izquierda, String operador, String derecha,
                                         Funcion funcion) {
        // El intermedio representa ++ y -- de float mediante + 1 y - 1.
        boolean ajusteUnitario = (operador.equals("+") || operador.equals("-"))
                && derecha.equals("1") && tipoDeValor(izquierda, funcion).equals("float");
        if (!tipoDeValor(izquierda, funcion).equals("float")
                || (!tipoDeValor(derecha, funcion).equals("float") && !ajusteUnitario)) {
            throw new UnsupportedOperationException("La operación flotante requiere dos operandos float");
        }
        cargarFlotante(izquierda, "$f0", funcion);
        cargarFlotante(ajusteUnitario ? "1.0" : derecha, "$f1", funcion);
        switch (operador) {
            case "+":
                instrucciones.add("add.s $f2, $f0, $f1");
                break;
            case "-":
                instrucciones.add("sub.s $f2, $f0, $f1");
                break;
            case "*":
                instrucciones.add("mul.s $f2, $f0, $f1");
                break;
            case "/":
            case "//":
                generarDivisionFlotante(operador.equals("//"));
                break;
            default:
                throw new UnsupportedOperationException("Operador flotante inválido: " + operador);
        }
    }

    /** Divide floats; // aplica floor y convierte a int si el resultado cabe. */
    private void generarDivisionFlotante(boolean entera) {
        int numero = ++contadorDivisiones;
        String error = "mips_div_" + numero + "_error";
        String fin = "mips_div_" + numero + "_fin";

        instrucciones.add("mtc1 $zero, $f2");
        instrucciones.add("c.eq.s $f1, $f2");
        instrucciones.add("bc1t " + error);
        instrucciones.add("nop");
        instrucciones.add("div.s $f2, $f0, $f1");

        if (entera) {
            cargarFlotante("-2147483648.0", "$f0", null);
            instrucciones.add("c.le.s $f0, $f2");
            instrucciones.add("bc1f " + error);
            instrucciones.add("nop");
            cargarFlotante("2147483648.0", "$f0", null);
            instrucciones.add("c.lt.s $f2, $f0");
            instrucciones.add("bc1f " + error);
            instrucciones.add("nop");
            instrucciones.add("floor.w.s $f2, $f2");
            instrucciones.add("mfc1 $t2, $f2");
        }

        instrucciones.add("j " + fin);
        instrucciones.add("nop");
        instrucciones.add(error + ":");
        instrucciones.add("li $v0, 10");
        instrucciones.add("syscall");
        instrucciones.add(fin + ":");
    }

    /** Las comparaciones mixtas convierten el int a float sin modificar su variable. */
    private void cargarNumeroFlotante(String valor, String registro, Funcion funcion) {
        if (tipoDeValor(valor, funcion).equals("int")) {
            cargarEntero(valor, "$t0", funcion);
            instrucciones.add("mtc1 $t0, " + registro);
            instrucciones.add("cvt.s.w " + registro + ", " + registro);
        } else {
            cargarFlotante(valor, registro, funcion);
        }
    }

    // ==================== Arreglos y direcciones de elementos ====================

    /** Coloca en un registro la dirección inicial de un arreglo global o local. */
    private void generarDireccionArreglo(String nombre, String registro, Funcion funcion) {
        if (funcion != null && funcion.locales.containsKey(nombre)) {
            instrucciones.add("li " + registro + ", " + funcion.desplazamientos.get(nombre));
            instrucciones.add("addu " + registro + ", $fp, " + registro);
        } else {
            String etiqueta = etiquetasGlobales.get(nombre);
            if (etiqueta == null) {
                throw new UnsupportedOperationException("Arreglo sin ubicación: " + nombre);
            }
            instrucciones.add("la " + registro + ", " + etiqueta);
        }
    }

    /** Obtiene la dirección base + índice * 4 en $t4; los límites ya vienen en el intermedio. */
    private void generarDireccionElemento(String acceso, Funcion funcion) {
        int apertura = acceso.indexOf('[');
        String nombre = acceso.substring(0, apertura);
        String indice = acceso.substring(apertura + 1, acceso.length() - 1);
        cargarEntero(indice, "$t3", funcion);
        instrucciones.add("sll $t3, $t3, 2");
        generarDireccionArreglo(nombre, "$t4", funcion);
        instrucciones.add("addu $t4, $t4, $t3");
    }

    /** Inicializa en cero todos los elementos, incluidos los que no tienen valor explícito. */
    private void inicializarArreglo(Declaracion arreglo, Funcion funcion) {
        int numero = ++contadorInicializacionesArreglos;
        String inicio = "mips_arreglo_" + numero + "_inicio";
        String fin = "mips_arreglo_" + numero + "_fin";
        generarDireccionArreglo(arreglo.nombre, "$t0", funcion);
        instrucciones.add("li $t1, " + arreglo.capacidad);
        instrucciones.add(inicio + ":");
        instrucciones.add("beq $t1, $zero, " + fin);
        instrucciones.add("nop");
        instrucciones.add("sw $zero, 0($t0)");
        instrucciones.add("addiu $t0, $t0, 4");
        instrucciones.add("addi $t1, $t1, -1");
        instrucciones.add("j " + inicio);
        instrucciones.add("nop");
        instrucciones.add(fin + ":");
    }

    // ==================== Carga y almacenamiento de valores ====================

    /** Carga palabras enteras: números, bool, char o direcciones de cadenas. */
    private void cargarEntero(String valor, String registro, Funcion funcion) {
        if (valor.startsWith("\"") && valor.endsWith("\"")) {
            String etiqueta = etiquetaCadena(valor.substring(1, valor.length() - 1));
            instrucciones.add("la " + registro + ", " + etiqueta);
        } else if (valor.startsWith("'") && valor.endsWith("'")) {
            instrucciones.add("li " + registro + ", " + valor.codePointAt(1));
        } else if (valor.equals("true") || valor.equals("false")) {
            instrucciones.add("li " + registro + ", " + (valor.equals("true") ? 1 : 0));
        } else if (valor.matches("-?[0-9]+")) {
            instrucciones.add("li " + registro + ", " + valor);
        } else {
            if (!esPalabraEntera(tipoDeValor(valor, funcion))) {
                throw new UnsupportedOperationException("El valor no se puede cargar en un registro entero: " + valor);
            }
            if (valor.contains("[")) {
                generarDireccionElemento(valor, funcion);
                instrucciones.add("lw " + registro + ", 0($t4)");
                return;
            }
            if (funcion != null && funcion.desplazamientos.containsKey(valor)) {
                accederLocal("lw", registro, funcion.desplazamientos.get(valor), "$fp");
                return;
            }
            String etiqueta = etiquetasGlobales.get(valor);
            if (etiqueta == null) {
                throw new UnsupportedOperationException("El valor no tiene una ubicación de memoria: " + valor);
            }
            instrucciones.add("lw " + registro + ", " + etiqueta);
        }
    }

    private void guardarEntero(String nombre, String registro, Funcion funcion) {
        if (!esPalabraEntera(tipoDeValor(nombre, funcion))) {
            throw new UnsupportedOperationException("El destino no admite almacenamiento en una palabra entera: " + nombre);
        }
        if (nombre.contains("[")) {
            generarDireccionElemento(nombre, funcion);
            instrucciones.add("sw " + registro + ", 0($t4)");
        } else if (funcion != null && funcion.desplazamientos.containsKey(nombre)) {
            accederLocal("sw", registro, funcion.desplazamientos.get(nombre), "$fp");
        } else {
            String etiqueta = etiquetasGlobales.get(nombre);
            if (etiqueta == null) {
                throw new UnsupportedOperationException("El destino no tiene una ubicación de memoria: " + nombre);
            }
            instrucciones.add("sw " + registro + ", " + etiqueta);
        }
    }

    /** Carga un literal o variable float en un registro de punto flotante. */
    private void cargarFlotante(String valor, String registro, Funcion funcion) {
        if (valor.matches("-?[0-9]+\\.[0-9]+")) {
            String etiqueta = constantesFlotantes.computeIfAbsent(valor, literal -> {
                String nombre = "constante_float_" + (constantesFlotantes.size() + 1);
                datos.add(nombre + ": .float " + literal);
                return nombre;
            });
            instrucciones.add("l.s " + registro + ", " + etiqueta);
        } else {
            if (!tipoDeValor(valor, funcion).equals("float")) {
                throw new UnsupportedOperationException("El valor no es float: " + valor);
            }
            if (valor.contains("[")) {
                generarDireccionElemento(valor, funcion);
                instrucciones.add("l.s " + registro + ", 0($t4)");
            } else if (funcion != null && funcion.desplazamientos.containsKey(valor)) {
                accederLocal("l.s", registro, funcion.desplazamientos.get(valor), "$fp");
            } else {
                String etiqueta = etiquetasGlobales.get(valor);
                if (etiqueta == null) {
                    throw new UnsupportedOperationException("El valor float no tiene una ubicación de memoria: " + valor);
                }
                instrucciones.add("l.s " + registro + ", " + etiqueta);
            }
        }
    }

    private void guardarFlotante(String nombre, String registro, Funcion funcion) {
        if (nombre.contains("[")) {
            generarDireccionElemento(nombre, funcion);
            instrucciones.add("s.s " + registro + ", 0($t4)");
        } else if (funcion != null && funcion.desplazamientos.containsKey(nombre)) {
            accederLocal("s.s", registro, funcion.desplazamientos.get(nombre), "$fp");
        } else {
            String etiqueta = etiquetasGlobales.get(nombre);
            if (etiqueta == null) {
                throw new UnsupportedOperationException("El destino float no tiene una ubicación de memoria: " + nombre);
            }
            instrucciones.add("s.s " + registro + ", " + etiqueta);
        }
    }

    /** Registra texto estático terminado en cero y devuelve su etiqueta. */
    private String etiquetaCadena(String texto) {
        return constantesCadenas.computeIfAbsent(texto, literal -> {
            String nombre = "constante_cadena_" + (constantesCadenas.size() + 1);
            String escapado = literal.replace("\\", "\\\\").replace("\"", "\\\"")
                    .replace("\t", "\\t").replace("\b", "\\b").replace("\f", "\\f");
            datos.add(nombre + ": .asciiz \"" + escapado + "\"");
            return nombre;
        });
    }

    // ==================== Entrada por consola ====================

    /** int/char en $v0 y float en $f0. */
    private void generarLectura(String nombre, Funcion funcion) {
        String tipo = tipoDeValor(nombre, funcion);
        switch (tipo) {
            case "int":
                instrucciones.add("li $v0, 5");
                break;
            case "float":
                instrucciones.add("li $v0, 6");
                break;
            case "char":
                instrucciones.add("li $v0, 12");
                break;
            default:
                throw new UnsupportedOperationException("read no admite el tipo " + tipo);
        }
        instrucciones.add("syscall");
        if (tipo.equals("float")) {
            guardarFlotante(nombre, "$f0", funcion);
        } else {
            guardarEntero(nombre, "$v0", funcion);
        }
    }

}
