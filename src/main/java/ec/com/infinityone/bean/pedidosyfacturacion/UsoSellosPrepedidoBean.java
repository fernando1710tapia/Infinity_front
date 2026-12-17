/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.com.infinityone.bean.pedidosyfacturacion;

import ec.com.infinityone.bean.actorcomercial.ComercializadoraBean;
import ec.com.infinityone.configuration.Fichero;
import ec.com.infinityone.modelo.Autotanque;
import ec.com.infinityone.modelo.Cliente;
import ec.com.infinityone.modelo.Conductor;
import ec.com.infinityone.modelo.EnvioPedido;
import ec.com.infinityone.modelo.EnvioUsoSello;
import ec.com.infinityone.modelo.UsoSello;
import ec.com.infinityone.modelo.Terminal;
import ec.com.infinityone.reusable.ReusableBean;
import ec.com.infinityone.serivicio.actorcomercial.ClienteServicio;
import ec.com.infinityone.serivicio.actorcomercial.ComercializadoraServicio;
import ec.com.infinityone.servicio.catalogo.TerminalServicio;
import ec.com.infinityone.servicio.pedidosyfacturacion.UsoSellosServicio;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;
import javax.faces.context.FacesContext;
import javax.imageio.ImageIO;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 *
 * @author david
 */
@Named("usoSellosPrepedidoBean")
@ViewScoped
public class UsoSellosPrepedidoBean extends ReusableBean implements Serializable {

    /*
     * Variable para acceder a los servicios de Comercialziadora
     */
    @Inject
    private ComercializadoraServicio comerServicio;
    /*
     * Variable para acceder a los servicios de Terminal
     */
    @Inject
    private TerminalServicio termServicio;
    /*
     * Variable para acceder a los servicios de Cliente
     */
    @Inject
    private ClienteServicio clienteServicio;
    /*
     * Variable para acceder a los servicios de UsoSello
     */
    @Inject
    private UsoSellosServicio usoSellosServicio;
    @Inject
    private ec.com.infinityone.servicio.catalogo.UsuarioServicio usuarioServicioPush;
    @Inject
    private ec.com.infinityone.servicio.notificacion.ExpoPushService expoPushService;
    /*
     * Variable Comercializadora
     */
    private ComercializadoraBean comercializadora;
    /*
     * Variable para almacenar los datos comercializadora
     */
    private List<ComercializadoraBean> listaComercializadora;
    /*
     * Variable Terminal
     */
    private Terminal terminal;
    /*
     * Variable para almacenar los datos comercializadora
     */
    private List<Terminal> listaTermianles;
    /*
     * Variable Cliente
     */
    private Cliente cliente;
    /*
     * Variable ClienteAux
     */
    private Cliente clienteAux;
    /*
     * Variable para almacenar los datos clientes
     */
    private List<Cliente> listaClientes;
    /*
     * Variable para almacenar el autotaqneu
     */
    private Autotanque autotanque;
    /*
     * Variable para almacenar un temporal autontaque
     */
    private Autotanque autotanqueAux;
    /*
     * Variable para almacenar una lista de autotanques
     */
    private List<Autotanque> listaAutotanque;
    /*
     * Variable para almacenar los datos del conductor
     */
    private Conductor conductor;
    /*
     * Variable para almacenar una lista de conductores
     */
    private List<Conductor> listaConductores;
    /*
     * Variable que almacena el código de la comercializadora
     */
    private String codComer;
    /*
     * Variable que almacena el código del terminal
     */
    private String codTerminal;
    /*
     * Variable que almacena el código del cliente
     */
    private String codCliente;
    /*
     * variable para establecer la fecha inicial para la busqueda
     */
    private Date fechaInicial;
    /*
     * variable para establecer la fecha final para la busqueda
     */
    private Date fechaFinal;
    /*
     * variable para establecer la fecha final para la busqueda
     */
    private Date fechaUso;
    /*
     * Variable para renderizar la pantalla
     */
    private boolean mostrarPantallaInicial;
    /*
     * Variable para renderizar la pantalla
     */
    private boolean mostrarPantallaAsignar;

    private EnvioUsoSello envioUsoSello;

    private List<EnvioUsoSello> listaEnvioUsoSellos;

    private String[] sellosConcatenados;

    private String[] sellosConcatenadosEnEdicion;

    private String[] pedidosConcatenados;

    private UsoSello usoSello;
    private UsoSello usoSelloOriginal;

    private String ultimoSello;

    // ft variable para enviar mensaje de error al modal
    private String usosellosBeanMensajeError;

    private boolean todosClientes;

    /*
     * Vairbale para almacenar el pdf generado
     */
    private StreamedContent pdfStream;

    private boolean esEdicionGlobal = false;

    private String fechaUsoSelloString;

    private boolean archivoListo;
    private String rutaPdfGenerado;

    /**
     * true cuando el prepedido ya tiene entrega de sellos guardada (modal
     * bloqueado).
     */
    private boolean soloLecturaSellos;

    /** PDF de sellos codificado en Base64 para mostrarlo en el visor modal. */
    private String pdfBase64;

    private static final String CONDUCTOR_GUARDADO_KEY = "__GUARDADO__";

    /** Cédula/RUC del conductor seleccionado en el combo del modal Sellos. */
    private String cedulaConductorSeleccionado;

    private String codComerUsaSellos;
    private String codTerminalUsaSellos;

    /**
     * Constructor por defecto
     */
    public UsoSellosPrepedidoBean() {
    }

    @PostConstruct
    /**
     * Funcion para inicializar variables
     */
    public void init() {

        reestablecer();
        mostrarPantallaInicial = true;
        mostrarPantallaAsignar = false;
        obtenerTerminales();
        obtenerComercializadora();
        obtenerAutotanque();
        obtenerConductores();
        todosClientes = false;
        sellosConcatenadosEnEdicion = new String[16];
    }

    public void inicializarValTanques() {
        autotanqueAux = new Autotanque();
        autotanqueAux.setCompartimento1(new BigDecimal(0));
        autotanqueAux.setCompartimento2(new BigDecimal(0));
        autotanqueAux.setCompartimento3(new BigDecimal(0));
        autotanqueAux.setCompartimento4(new BigDecimal(0));
        autotanqueAux.setCompartimento5(new BigDecimal(0));
        autotanqueAux.setCompartimento6(new BigDecimal(0));
        autotanqueAux.setCompartimento7(new BigDecimal(0));
        autotanqueAux.setCompartimento8(new BigDecimal(0));
        autotanqueAux.setCompartimento9(new BigDecimal(0));
        autotanqueAux.setCompartimento10(new BigDecimal(0));
        seleccionarConductorDeAutotanque();
        calcularSellosUsados();
    }

    public void reestablecer() {
        codComer = "";
        codTerminal = "";
        codCliente = "";
        ultimoSello = "";
        mostrarPantallaAsignar = false;
        // codTerminal = "";
        comercializadora = new ComercializadoraBean();
        terminal = new Terminal();
        cliente = new Cliente();
        clienteAux = new Cliente();
        autotanque = new Autotanque();
        autotanqueAux = new Autotanque();
        conductor = new Conductor();
        listaEnvioUsoSellos = new ArrayList<>();
        envioUsoSello = new EnvioUsoSello();
        usoSello = new UsoSello();
        esEdicionGlobal = false;
        sellosConcatenadosEnEdicion = new String[16];
        Arrays.fill(sellosConcatenadosEnEdicion, "");
        fechaUso = new Date();
        soloLecturaSellos = false;
        pdfBase64 = null;
        archivoListo = false;
        rutaPdfGenerado = null;
        cedulaConductorSeleccionado = null;
        codComerUsaSellos = "";
        codTerminalUsaSellos = "";
    }

    public void obtenerComercializadora() {
        listaComercializadora = new ArrayList<>();
        listaComercializadora = comerServicio.obtenerComercializadorasActivas();
        if (!listaComercializadora.isEmpty()) {
            habilitarBusqueda();
        }
    }

    public void seleccionarComerc(int busqueda) {
        if (comercializadora != null) {
            codComer = comercializadora.getCodigo();
        }
    }

    public void obtenerTerminales() {
        listaTermianles = new ArrayList<>();
        listaTermianles = termServicio.obtenerTerminal();
    }

    public void seleccionarTerminal(int busqueda) {
        if (terminal != null) {
            codTerminal = terminal.getCodigo();
            List<Cliente> listaClientesAux = new ArrayList<>();
            listaClientes = new ArrayList<>();
            if (busqueda == 1) {
                listaClientesAux = clienteServicio.obtenerClientesActivosPorComercializadora(codComer);
            } else {
                listaClientesAux = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
                todosClientes = false;
            }
            for (int i = 0; i < listaClientesAux.size(); i++) {
                if (listaClientesAux.get(i).getCodigoterminaldefecto().getCodigo().equals(codTerminal)) {
                    listaClientes.add(listaClientesAux.get(i));
                }
            }
            // factura.setCodTerminal(terminal.getCodigo());
        } else {
            codTerminal = "-1";
            listaClientes = new ArrayList<>();
            if (busqueda == 1) {
                listaClientes = clienteServicio.obtenerClientesActivosPorComercializadora(codComer);
            } else {
                listaClientes = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
            }
        }
    }

    public void obtenerAutotanque() {
        try {
            url = new URL(Fichero.getRUTASERVICIOSPERSISTENCIA().trim() + "ec.com.infinity.modelo.autotanque");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            listaAutotanque = new ArrayList<>();
            autotanque = new Autotanque();
            conductor = new Conductor();
            InputStreamReader reader = new InputStreamReader(connection.getInputStream());

            BufferedReader br = new BufferedReader(reader);
            String tmp = null;
            String respuesta = "";
            while ((tmp = br.readLine()) != null) {
                respuesta += tmp;
            }
            JSONObject autotanqueJson = new JSONObject(respuesta);
            JSONArray retorno = autotanqueJson.getJSONArray("retorno");
            for (int indice = 0; indice < retorno.length(); indice++) {
                JSONObject autoT = retorno.getJSONObject(indice);
                JSONObject cond = autoT.getJSONObject("cedularuc");

                autotanque.setPlaca(autoT.getString("placa"));
                autotanque.setVolumentotal(autoT.getBigDecimal("volumentotal"));
                autotanque.setCompartimento1(autoT.getBigDecimal("compartimento1"));
                autotanque.setCompartimento2(autoT.getBigDecimal("compartimento2"));
                autotanque.setCompartimento3(autoT.getBigDecimal("compartimento3"));
                autotanque.setCompartimento4(autoT.getBigDecimal("compartimento4"));
                autotanque.setCompartimento5(autoT.getBigDecimal("compartimento5"));
                autotanque.setCompartimento6(autoT.getBigDecimal("compartimento6"));
                autotanque.setCompartimento7(autoT.getBigDecimal("compartimento7"));
                autotanque.setCompartimento8(autoT.getBigDecimal("compartimento8"));
                autotanque.setCompartimento9(autoT.getBigDecimal("compartimento9"));
                autotanque.setCompartimento10(autoT.getBigDecimal("compartimento10"));
                autotanque.setActivo(autoT.getBoolean("activo"));
                autotanque.setUsuarioactual(autoT.getString("usuarioactual"));
                conductor.setCedularuc(cond.getString("cedularuc"));
                conductor.setNombre(cond.getString("nombre"));
                conductor.setActivo(cond.getBoolean("activo"));
                autotanque.setCedularuc(conductor);
                listaAutotanque.add(autotanque);
                autotanque = new Autotanque();
                conductor = new Conductor();
            }
            System.out.println(connection.getResponseCode());
            System.out.println(connection.getResponseMessage());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void obtenerConductores() {
        listaConductores = new ArrayList<>();
        HttpURLConnection connection = null;
        try {
            url = new URL(Fichero.getRUTASERVICIOSPERSISTENCIA().trim() + "ec.com.infinity.modelo.conductor");
            connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int responseCode = connection.getResponseCode();
            System.out.println(responseCode);
            System.out.println(connection.getResponseMessage());
            if (responseCode != 200) {
                return;
            }

            StringBuilder respuesta = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                String tmp;
                while ((tmp = br.readLine()) != null) {
                    respuesta.append(tmp);
                }
            }
            JSONObject conductorJson = new JSONObject(respuesta.toString());
            if (conductorJson.isNull("retorno")) {
                return;
            }
            JSONArray retorno = conductorJson.getJSONArray("retorno");
            java.util.Set<String> cedulasVistas = new java.util.HashSet<>();
            for (int indice = 0; indice < retorno.length(); indice++) {
                if (retorno.isNull(indice)) {
                    continue;
                }
                JSONObject item = retorno.getJSONObject(indice);
                String ced = item.optString("cedularuc", "").trim();
                String nom = item.optString("nombre", "").trim();
                boolean activo = item.optBoolean("activo", false);
                if (!activo || ced.isEmpty() || !cedulasVistas.add(ced)) {
                    continue;
                }
                Conductor condItem = new Conductor();
                condItem.setCedularuc(ced);
                condItem.setNombre(nom);
                condItem.setActivo(true);
                condItem.setUsuarioactual(item.optString("usuarioactual", ""));
                listaConductores.add(condItem);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public void seleccionarCliente(int busqueda) {
        if (cliente != null) {
            codCliente = cliente.getClientePK().getCodigo();
            clienteAux = cliente;
            // for (int i = 0; i < listaTermianles.size(); i++) {
            // if
            // (listaTermianles.get(i).getCodigo().equals(cliente.getCodigoterminaldefecto().getCodigo()))
            // {
            // terminal = listaTermianles.get(i);
            // break;
            // }
            // }
            seleccionarTerminal(busqueda);
        } else {
            codCliente = "-1";
        }
    }

    public void habilitarBusquedaAnterior() {
        if (dataUser.getUser() != null) {
            if (dataUser.getUser().getNiveloperacion().equals("cero")) {
                habilitarComer = true;
            }
            if (dataUser.getUser().getNiveloperacion().equals("adco")) {
                habilitarComer = false;
                for (int i = 0; i < listaComercializadora.size(); i++) {
                    if (listaComercializadora.get(i).getCodigo()
                            .equals(dataUser.getUser().getCodigocomercializadora())) {
                        this.comercializadora = listaComercializadora.get(i);
                        if (comercializadora != null) {
                            codComer = comercializadora.getCodigo();
                        }
                    }
                }
            }
            if (dataUser.getUser().getNiveloperacion().equals("usac")) {
                habilitarComer = false;
                habilitarTerminal = false;
                for (int i = 0; i < listaComercializadora.size(); i++) {
                    if (listaComercializadora.get(i).getCodigo()
                            .equals(dataUser.getUser().getCodigocomercializadora())) {
                        this.comercializadora = listaComercializadora.get(i);
                        if (comercializadora != null) {
                            codComer = comercializadora.getCodigo();
                        }
                    }

                }

            }
        }
    }

    public void habilitarBusqueda() {
        if (dataUser.getUser() != null) {
            switch (dataUser.getUser().getNiveloperacion()) {
                case "cero":
                    habilitarComer = true;
                    habilitarTerminal = true;
                    break;
                case "adco":
                    habilitarComer = false;
                    habilitarTerminal = true;
                    for (int i = 0; i < listaComercializadora.size(); i++) {
                        if (listaComercializadora.get(i).getCodigo()
                                .equals(dataUser.getUser().getCodigocomercializadora())) {
                            this.comercializadora = listaComercializadora.get(i);
                        }
                    }
                    seleccionarComerc();
                    // listaClientes =
                    // clienteServicio.obtenerClientesPorComercializadora(comercializadora.getCodigo());
                    break;
                case "usac":
                    habilitarComer = false;
                    habilitarTerminal = false;
                    for (int i = 0; i < listaComercializadora.size(); i++) {
                        if (listaComercializadora.get(i).getCodigo()
                                .equals(dataUser.getUser().getCodigocomercializadora())) {
                            this.comercializadora = listaComercializadora.get(i);
                        }

                    }
                    if (comercializadora.getCodigo() != null) {
                        seleccionarComerc();
                    } else {
                        this.dialogo(FacesMessage.SEVERITY_FATAL, "La comercializadora se encuentra deshabilitada");
                    }
                    break;
                case "agco":
                    habilitarComer = false;
                    habilitarTerminal = false;
                    for (int i = 0; i < listaComercializadora.size(); i++) {
                        if (listaComercializadora.get(i).getCodigo()
                                .equals(dataUser.getUser().getCodigocomercializadora())) {
                            comercializadora = listaComercializadora.get(i);
                            break;
                        }
                    }
                    seleccionarComerc();
                    for (int i = 0; i < listaTermianles.size(); i++) {
                        if (listaTermianles.get(i).getCodigo().equals(dataUser.getUser().getCodigoterminal())) {
                            terminal = listaTermianles.get(i);
                            break;
                        }
                    }
                    seleccionarTerminal(1);
                    break;
                default:
                    break;
            }
        }
    }

    public void seleccionarComerc() {
        if (comercializadora != null) {
            codComer = comercializadora.getCodigo();
            // codAbas = comercializadora.getCodigoAbas();
            // nombComer = comercializadora.getNombre();
        }
    }

    public void asignacion() {

        reestablecer();
        habilitarBusqueda();
        mostrarPantallaAsignar = true;
        mostrarPantallaInicial = false;
    }

    public void asignacionAntes() {
        reestablecer();
        mostrarPantallaAsignar = true;
        mostrarPantallaInicial = false;
    }

    public void consultarUsoSellos() {
        if (comercializadora != null && terminal != null && fechaInicial != null && fechaFinal != null) {
            DateFormat date = new SimpleDateFormat("yyyy/MM/dd");
            /* fechas para hacer la consulta */
            String fechaI = date.format(fechaInicial);
            String fechaF = date.format(fechaFinal);
            listaEnvioUsoSellos = new ArrayList<>();
            JSONArray retorno = usoSellosServicio.buscarUsoSellos(codComer, codTerminal, fechaI, fechaF);
            if (retorno.isEmpty()) {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "NO SE ENCONTRARON SELLOS");
            } else {
                for (int indice = 0; indice < retorno.length(); indice++) {
                    if (!retorno.isNull(indice)) {
                        JSONObject envioUso = retorno.getJSONObject(indice);

                        envioUsoSello.setCodigocomercializadora(envioUso.getString("codigocomercializadora"));
                        envioUsoSello.setCodigoterminal(envioUso.getString("codigoterminal"));
                        envioUsoSello.setCodigocliente(envioUso.getString("codigocliente"));
                        envioUsoSello.setPlaca(envioUso.getString("placa"));
                        envioUsoSello.setFecha(envioUso.getString("fecha"));
                        envioUsoSello.setNombreconductor(envioUso.getString("nombreconductor"));
                        envioUsoSello.setNombrecliente(envioUso.getString("nombrecliente"));
                        envioUsoSello.setNp1(envioUso.getString("np1"));
                        envioUsoSello.setSelloconcatenado(envioUso.getString("selloconcatenado"));
                        envioUsoSello.setNpconcatenada(envioUso.getString("npconcatenada"));

                        listaEnvioUsoSellos.add(envioUsoSello);

                        envioUsoSello = new EnvioUsoSello();
                    }
                }
            }
        } else {
            this.dialogo(FacesMessage.SEVERITY_WARN,
                    "Debe seleccionar una comercializadora, un terminal y establecer fechas para realizar la búsqueda");
        }
    }

    public void obtenerUltimoUsoSello() {
        if (!codComer.isEmpty() && !codTerminal.isEmpty()) {
            ultimoSello = usoSellosServicio.buscarUltimoSello(codComer, codTerminal);
        } else {
            this.dialogo(FacesMessage.SEVERITY_WARN,
                    "Debe seleccionar una comercializadora y un terminal, para encontrar el último sello");
        }
    }

    public void calcularSellosUsados() {
        if (ultimoSello != null && !ultimoSello.trim().isEmpty()
                && autotanque != null && autotanque.getPlaca() != null && !autotanque.getPlaca().isEmpty()) {
            int sello = Integer.parseInt(ultimoSello.trim());
            int numeroSellos = 0;
            BigDecimal menosUno = BigDecimal.valueOf(-1.0);
            int contador = 0;
            // Preservar np1..np6 ya precargadas o digitadas; solo reiniciar los sellos
            // calculados
            if (usoSello == null) {
                usoSello = new UsoSello();
            } else {
                usoSello.setSello1(null);
                usoSello.setSello2(null);
                usoSello.setSello3(null);
                usoSello.setSello4(null);
                usoSello.setSello5(null);
                usoSello.setSello6(null);
                usoSello.setSello7(null);
                usoSello.setSello8(null);
                usoSello.setSello9(null);
                usoSello.setSello10(null);
                usoSello.setSello11(null);
                usoSello.setSello12(null);
                usoSello.setSello13(null);
                usoSello.setSello14(null);
                usoSello.setSello15(null);
                usoSello.setSello16(null);
            }
            if (!autotanque.getCompartimento1().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento2().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento3().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento4().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento5().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento6().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento7().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento8().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento8().equals(menosUno)) {
                contador++;
            }
            if (!autotanque.getCompartimento8().equals(menosUno)) {
                contador++;
            }
            numeroSellos = contador * 2;
            for (int i = 0; i < numeroSellos; i++) {
                sello += 1;
                if (usoSello.getSello1() == null) {
                    usoSello.setSello1(BigInteger.valueOf(sello));
                } else if (usoSello.getSello2() == null) {
                    usoSello.setSello2(BigInteger.valueOf(sello));
                } else if (usoSello.getSello3() == null) {
                    usoSello.setSello3(BigInteger.valueOf(sello));
                } else if (usoSello.getSello4() == null) {
                    usoSello.setSello4(BigInteger.valueOf(sello));
                } else if (usoSello.getSello5() == null) {
                    usoSello.setSello5(BigInteger.valueOf(sello));
                } else if (usoSello.getSello6() == null) {
                    usoSello.setSello6(BigInteger.valueOf(sello));
                } else if (usoSello.getSello7() == null) {
                    usoSello.setSello7(BigInteger.valueOf(sello));
                } else if (usoSello.getSello8() == null) {
                    usoSello.setSello8(BigInteger.valueOf(sello));
                } else if (usoSello.getSello9() == null) {
                    usoSello.setSello9(BigInteger.valueOf(sello));
                } else if (usoSello.getSello10() == null) {
                    usoSello.setSello10(BigInteger.valueOf(sello));
                } else if (usoSello.getSello11() == null) {
                    usoSello.setSello11(BigInteger.valueOf(sello));
                } else if (usoSello.getSello12() == null) {
                    usoSello.setSello12(BigInteger.valueOf(sello));
                } else if (usoSello.getSello13() == null) {
                    usoSello.setSello13(BigInteger.valueOf(sello));
                } else if (usoSello.getSello14() == null) {
                    usoSello.setSello14(BigInteger.valueOf(sello));
                } else if (usoSello.getSello15() == null) {
                    usoSello.setSello15(BigInteger.valueOf(sello));
                } else if (usoSello.getSello16() == null) {
                    usoSello.setSello16(BigInteger.valueOf(sello));
                }
            }
        }
    }

    /**
     * Push a cada cliente de los pedidos que lleva el tanquero (solo PYS). Un
     * mensaje por cliente, con todos sus productos. Nunca interrumpe el guardado.
     */
    private void notificarSellosClientes() {
        try {
            if (codComer == null || !"2".equals(codComer.trim().replaceFirst("^0+(?!$)", ""))) {
                return; // solo comercializadora PYS
            }
            Date fechaConsulta = fechaUso != null ? fechaUso : new Date();
            String fecha = new SimpleDateFormat("yyyy/MM/dd").format(fechaConsulta);
            String placa = (autotanque != null && autotanque.getPlaca() != null) ? autotanque.getPlaca().trim() : "";
            if (placa.isEmpty() && this.prepedidoActual != null && this.prepedidoActual.getPrepedido() != null
                    && this.prepedidoActual.getPrepedido().getCodigoautotanque() != null) {
                placa = this.prepedidoActual.getPrepedido().getCodigoautotanque().trim();
            }

            // Solo las notas de pedido de ESTE guardado (np1..np6); la consulta devuelve
            // todo lo de la placa en la fecha, incluidos despachos anteriores.
            java.util.Set<String> npsGuardado = new java.util.HashSet<>();
            if (usoSello != null) {
                Object[] nps = { usoSello.getNp1(), usoSello.getNp2(), usoSello.getNp3(), usoSello.getNp4(),
                        usoSello.getNp5(), usoSello.getNp6() };
                for (Object np : nps) {
                    if (np != null && !np.toString().trim().isEmpty() && !"0".equals(np.toString().trim())) {
                        npsGuardado.add(np.toString().trim());
                    }
                }
            }

            JSONArray items = (!placa.isEmpty() && codTerminal != null && !codTerminal.trim().isEmpty())
                    ? usoSellosServicio.buscarSellosCliente(codComer, codTerminal, placa, fecha)
                    : null;
            int totalItems = items != null ? items.length() : 0;
            System.out.println("[ExpoPush] Sellos: NP del guardado=" + npsGuardado + ", items recibidos=" + totalItems);

            // cliente -> nombre ; cliente -> (producto -> volumen)
            Map<String, String> nombres = new java.util.LinkedHashMap<>();
            Map<String, Map<String, BigDecimal>> productos = new java.util.LinkedHashMap<>();
            if (items != null && items.length() > 0) {
                for (int i = 0; i < items.length(); i++) {
                    if (!items.isNull(i)) {
                        JSONObject d = items.getJSONObject(i);
                        System.out.println("[ExpoPush]   item numero=" + d.optString("numero") + " cliente="
                                + d.optString("codigocliente") + " producto=" + d.optString("nombreproducto")
                                + " vol=" + d.optString("volumennaturalautorizado") + " np1=" + d.optString("np1"));
                    }
                }
                for (int i = 0; i < items.length(); i++) {
                    if (items.isNull(i)) {
                        continue;
                    }
                    JSONObject it = items.getJSONObject(i);
                    if (!npsGuardado.isEmpty() && !npsGuardado.contains(it.optString("numero", "").trim())) {
                        continue; // nota de pedido de otro despacho
                    }
                    String cli = it.optString("codigocliente", "").trim();
                    if (cli.isEmpty()) {
                        continue;
                    }
                    nombres.putIfAbsent(cli, it.optString("nombrecliente", "").trim());
                    String prod = it.optString("nombreproducto", "").trim();
                    if (prod.endsWith(".")) {
                        prod = prod.substring(0, prod.length() - 1).trim();
                    }
                    BigDecimal vol;
                    try {
                        vol = new BigDecimal(it.optString("volumennaturalautorizado", "0").trim());
                    } catch (NumberFormatException nfe) {
                        vol = BigDecimal.ZERO;
                    }
                    Map<String, BigDecimal> prodsCli = productos.computeIfAbsent(cli,
                            k -> new java.util.LinkedHashMap<>());
                    if (!prod.isEmpty() || vol.compareTo(BigDecimal.ZERO) > 0) {
                        prodsCli.merge(prod, vol, BigDecimal::add);
                    }
                }
            }

            // Respaldo para flujo de Banco (NPB) o cuando la NP no existe en notapedido de Infinity:
            // armar con los datos disponibles en pantalla / prepedidoActual.
            String cliLocal = codCliente != null ? codCliente.trim() : "";
            String nomCliLocal = (clienteAux != null && clienteAux.getNombrecomercial() != null)
                    ? clienteAux.getNombrecomercial().trim()
                    : "";
            if (this.prepedidoActual != null && this.prepedidoActual.getPrepedido() != null
                    && this.prepedidoActual.getPrepedido().getCodigocliente() != null) {
                Cliente cliPrep = this.prepedidoActual.getPrepedido().getCodigocliente();
                if (cliLocal.isEmpty() && cliPrep.getClientePK() != null && cliPrep.getClientePK().getCodigo() != null) {
                    cliLocal = cliPrep.getClientePK().getCodigo().trim();
                }
                if (nomCliLocal.isEmpty() && cliPrep.getNombrecomercial() != null) {
                    nomCliLocal = cliPrep.getNombrecomercial().trim();
                }
            }

            boolean esFlujoBanco = (this.prepedidoActual != null && this.prepedidoActual.isGeneradaNpBanco());
            if (!cliLocal.isEmpty() && (productos.isEmpty() || (esFlujoBanco && !productos.containsKey(cliLocal)))) {
                System.out.println("[ExpoPush] Sellos: usando datos disponibles del prepedido/flujo Banco para cliente "
                        + cliLocal);
                nombres.putIfAbsent(cliLocal, nomCliLocal);
                Map<String, BigDecimal> prodsCli = productos.computeIfAbsent(cliLocal,
                        k -> new java.util.LinkedHashMap<>());
                if (this.prepedidoActual != null && this.prepedidoActual.getDetalle() != null) {
                    for (ec.com.infinityone.modelo.Detalleprepedido det : this.prepedidoActual.getDetalle()) {
                        if (det == null || Boolean.FALSE.equals(det.getActivo())) {
                            continue;
                        }
                        if (det.getAutorizado() != null && !"SI".equalsIgnoreCase(det.getAutorizado().trim())) {
                            continue;
                        }
                        BigDecimal volAut = det.getVolumennaturalautorizado() != null
                                ? det.getVolumennaturalautorizado()
                                : BigDecimal.ZERO;
                        if (volAut.compareTo(BigDecimal.ZERO) <= 0) {
                            continue;
                        }
                        String prod = (det.getProducto() != null && det.getProducto().getNombre() != null)
                                ? det.getProducto().getNombre().trim()
                                : "";
                        if (prod.endsWith(".")) {
                            prod = prod.substring(0, prod.length() - 1).trim();
                        }
                        prodsCli.merge(prod, volAut, BigDecimal::add);
                    }
                }
            }

            if (productos.isEmpty()) {
                System.out.println("[ExpoPush] Sellos: sin datos de cliente para notificar en placa " + placa);
                return;
            }

            for (Map.Entry<String, Map<String, BigDecimal>> e : productos.entrySet()) {
                String cli = e.getKey();
                StringBuilder detalle = new StringBuilder();
                for (Map.Entry<String, BigDecimal> p : e.getValue().entrySet()) {
                    String nomProd = p.getKey() != null ? p.getKey().trim() : "";
                    BigDecimal volProd = p.getValue();
                    boolean tieneVol = volProd != null && volProd.compareTo(BigDecimal.ZERO) > 0;
                    if (nomProd.isEmpty() && !tieneVol) {
                        continue;
                    }
                    if (detalle.length() > 0) {
                        detalle.append(" ; ");
                    }
                    if (!nomProd.isEmpty() && tieneVol) {
                        detalle.append(nomProd).append(" ")
                                .append(volProd.stripTrailingZeros().toPlainString()).append(" galones");
                    } else if (!nomProd.isEmpty()) {
                        detalle.append(nomProd);
                    } else {
                        detalle.append(volProd.stripTrailingZeros().toPlainString()).append(" galones");
                    }
                }
                String token = usuarioServicioPush.obtenerPushTokenActivo(cli);
                if (token == null) {
                    System.out.println("[ExpoPush] Sellos: cliente " + cli + " sin token activo, se omite.");
                    continue;
                }
                expoPushService.enviarSellosEntregados(token, cli, nombres.get(cli), placa, detalle.toString());
            }
        } catch (Exception ex) {
            System.out.println("[ExpoPush] Error notificando sellos: " + ex.getMessage());
        }
    }

    public void adquirirUsoSello(boolean esInsert) {
        if (soloLecturaSellos || (this.prepedidoActual != null && this.prepedidoActual.isSellosProcesados())) {
            this.dialogo(FacesMessage.SEVERITY_WARN,
                    "Los sellos de este prepedido ya fueron procesados y no se pueden modificar.");
            return;
        }
        if (usoSello == null || usoSello.getNp1() == null || usoSello.getNp1().trim().isEmpty()) {
            this.dialogo(FacesMessage.SEVERITY_WARN,
                    "Debe ingresar al menos la Nota de pedido 1 antes de procesar los sellos.");
            return;
        }
        String nombreConductorSeleccionado = obtenerNombreConductorSeleccionado();
        if (nombreConductorSeleccionado.isEmpty()) {
            this.dialogo(FacesMessage.SEVERITY_WARN,
                    "Debe seleccionar un conductor antes de procesar los sellos.");
            return;
        }
        int SUCCESS_CODE = -1;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        String dateI = sdf.format(new Date());

        DateFormat date = new SimpleDateFormat("yyyy-MM-dd'T'11:00:00'Z'");
        /* fecha para insertar */
        String fechaUsoStr = date.format(fechaUso);

        // FT:: 2025-07-25 añadir control de existencia de cada sello usado en el
        // inventario del terminal que lo quiere usar.
        String respuestavalidarExistenciaSelloUsado = "";
        String respuestaEliminacionSellosEnPantalla = "";
        respuestavalidarExistenciaSelloUsado = validarExistenciaSelloUsado(codComer, codTerminal, usoSello);

        if (!codComer.isEmpty() && !codTerminal.isEmpty() && !codCliente.isEmpty() && !autotanque.getPlaca().isEmpty()
                && respuestavalidarExistenciaSelloUsado.isEmpty()) {

            if (esInsert && !esEdicionGlobal) {
                usoSelloOriginal = new UsoSello();
            } else {

                // FT:: 2026-02-16 añadir control de sellos eliminados en el pantalla, como
                // proceso de actualizar.
                // SE DEBE desmarcar los sellos eliminados de la pantalla, en la tabla
                // detalleterminalsello
                respuestaEliminacionSellosEnPantalla = validarEliminacionSellosEnPantalla(usoSelloOriginal);

            }
            JSONObject usoSelloPost = new JSONObject();
            JSONObject usoSelloPK = new JSONObject();
            EnvioUsoSello usoSelloImpresion = new EnvioUsoSello();
            usoSelloImpresion.setSelloconcatenado("");
            LocalDateTime fechaActual = LocalDateTime.now().withHour(12);
            long timestamp = fechaActual.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

            // ft completar objeto usoSello para impresion (y para reabrir en solo lectura)
            usoSelloImpresion.setCodigocomercializadora(codComer);
            usoSelloImpresion.setCodigoterminal(codTerminal);
            usoSelloImpresion.setCodigocliente(codCliente);
            usoSelloImpresion.setNombrecliente(clienteAux.getNombrecomercial());
            usoSelloImpresion.setPlaca(autotanque.getPlaca());
            usoSelloImpresion.setNombreconductor(nombreConductorSeleccionado);
            usoSelloImpresion
                    .setFecha(new SimpleDateFormat("yyyy/MM/dd").format(fechaUso != null ? fechaUso : new Date()));
            usoSelloImpresion.setNp1(usoSello.getNp1() != null ? usoSello.getNp1().trim() : "");
            StringBuilder npConcat = new StringBuilder();
            String[] npsGuardar = { usoSello.getNp1(), usoSello.getNp2(), usoSello.getNp3(),
                    usoSello.getNp4(), usoSello.getNp5(), usoSello.getNp6() };
            for (String npVal : npsGuardar) {
                if (npVal != null && !npVal.trim().isEmpty()) {
                    if (npConcat.length() > 0) {
                        npConcat.append(";");
                    }
                    npConcat.append(npVal.trim());
                }
            }
            usoSelloImpresion.setNpconcatenada(npConcat.toString());

            if (usoSello.getSello1() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello1().toString() + ";");

            }

            if (usoSello.getSello2() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello2().toString() + ";");

            }
            if (usoSello.getSello3() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello3().toString() + ";");

            }
            if (usoSello.getSello4() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello4().toString() + ";");

            }
            if (usoSello.getSello5() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello5().toString() + ";");

            }
            if (usoSello.getSello6() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello6().toString() + ";");

            }
            if (usoSello.getSello7() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello7().toString() + ";");

            }
            if (usoSello.getSello8() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello8().toString() + ";");

            }

            if (usoSello.getSello9() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello9().toString() + ";");

            }

            if (usoSello.getSello10() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello10().toString() + ";");

            }

            if (usoSello.getSello11() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello11().toString() + ";");

            }

            if (usoSello.getSello12() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello12().toString() + ";");

            }
            if (usoSello.getSello13() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello13().toString() + ";");

            }
            if (usoSello.getSello14() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello14().toString() + ";");

            }
            if (usoSello.getSello15() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello15().toString() + ";");

            }
            if (usoSello.getSello16() != null) {

                usoSelloImpresion.setSelloconcatenado(
                        usoSelloImpresion.getSelloconcatenado().trim() + usoSello.getSello16().toString() + ";");

            }

            usoSelloPK.put("codigocomercializadora", codComer);
            usoSelloPK.put("codigoterminal", codTerminal);
            usoSelloPK.put("codigocliente", codCliente);
            usoSelloPK.put("placa", autotanque.getPlaca());
            usoSelloPK.put("np1", usoSello.getNp1() != null ? usoSello.getNp1().trim() : "");

            usoSelloPost.put("usoselloPK", usoSelloPK);

            // if (esEdicionGlobal) {
            // String f = fechaUsoSelloString.replace("/", "-") + "T12:08:58.299-0500";
            // usoSelloPost.put("fecha", f);
            // } else {
            // usoSelloPost.put("fecha", timestamp);
            // }
            usoSelloPost.put("fecha", fechaUsoStr);
            usoSelloPost.put("nombreconductor", nombreConductorSeleccionado);
            usoSelloPost.put("nombrecliente", clienteAux.getNombrecomercial());
            usoSelloPost.put("np6", usoSello.getNp6() != null ? usoSello.getNp6().trim() : "");
            usoSelloPost.put("np5", usoSello.getNp5() != null ? usoSello.getNp5().trim() : "");
            usoSelloPost.put("np4", usoSello.getNp4() != null ? usoSello.getNp4().trim() : "");
            usoSelloPost.put("np3", usoSello.getNp3() != null ? usoSello.getNp3().trim() : "");
            usoSelloPost.put("np2", usoSello.getNp2() != null ? usoSello.getNp2().trim() : "");
            usoSelloPost.put("sello16", usoSello.getSello16());
            usoSelloPost.put("sello15", usoSello.getSello15());
            usoSelloPost.put("sello14", usoSello.getSello14());
            usoSelloPost.put("sello13", usoSello.getSello13());
            usoSelloPost.put("sello12", usoSello.getSello12());
            usoSelloPost.put("sello11", usoSello.getSello11());
            usoSelloPost.put("sello10", usoSello.getSello10());
            usoSelloPost.put("sello9", usoSello.getSello9());
            usoSelloPost.put("sello8", usoSello.getSello8());
            usoSelloPost.put("sello7", usoSello.getSello7());
            usoSelloPost.put("sello6", usoSello.getSello6());
            usoSelloPost.put("sello5", usoSello.getSello5());
            usoSelloPost.put("sello4", usoSello.getSello4());
            usoSelloPost.put("sello3", usoSello.getSello3());
            usoSelloPost.put("sello2", usoSello.getSello2());
            usoSelloPost.put("sello1", usoSello.getSello1());
            usoSelloPost.put("usuarioactual", dataUser.getUser().getNombrever());
            usoSelloPost.put("fechahoraregistro", dateI);

            String comerUsaEnviar = codComer;
            String termUsaEnviar = codTerminal;
            if (isMostrarColumnasUsaSellos()) {
                if (codComerUsaSellos != null && !codComerUsaSellos.trim().isEmpty()) {
                    comerUsaEnviar = codComerUsaSellos.trim();
                }
                if (codTerminalUsaSellos != null && !codTerminalUsaSellos.trim().isEmpty()
                        && !"-1".equals(codTerminalUsaSellos.trim())) {
                    termUsaEnviar = codTerminalUsaSellos.trim();
                }
            }
            usoSelloPost.put("codigocomercializadorausasellos", comerUsaEnviar);
            usoSelloPost.put("codigoterminalusasellos", termUsaEnviar);
            usoSelloImpresion.setCodigocomercializadorausasellos(comerUsaEnviar);
            usoSelloImpresion.setCodigoterminalusasellos(termUsaEnviar);

            if (esInsert && !esEdicionGlobal) {
                SUCCESS_CODE = usoSellosServicio.adquirirUsoSellos(usoSelloPost);
            } else {
                SUCCESS_CODE = usoSellosServicio.actualizarUsoSellos(usoSelloPost);
            }
            System.out.println("FT::METODO adquirirUsoSello():. " + SUCCESS_CODE);
            if (SUCCESS_CODE == 200) {
                System.out.println(
                        "FT::METODO adquirirUsoSello():. " + SUCCESS_CODE + " DENTRO DEL if (SUCCESS_CODE == 200) {");
                generarReporteAux(usoSelloImpresion);
                if (this.prepedidoActual != null) {
                    this.prepedidoActual.setSellosProcesados(true);
                    this.prepedidoActual.setEnvioUsoSello(usoSelloImpresion);
                    this.prepedidoActual.setRutaPdfSellos(this.rutaPdfGenerado);
                    vincularNpEnDetallePrepedidoSiFalta(usoSello.getNp1());
                }
                this.soloLecturaSellos = true;
                if (this.archivoListo && this.pdfBase64 != null && !this.pdfBase64.isEmpty()) {
                    this.dialogo(FacesMessage.SEVERITY_INFO, "Sellos procesados exitosamente");
                } else {
                    this.dialogo(FacesMessage.SEVERITY_WARN,
                            "Sellos procesados exitosamente, pero no se pudo generar el PDF de sellos");
                }
                notificarSellosClientes();
                org.primefaces.PrimeFaces.current().ajax().update("form:dt-products", "form:messages");
                org.primefaces.PrimeFaces.current().executeScript("PF('sellosDialog').hide();");
                if (this.archivoListo && this.pdfBase64 != null && !this.pdfBase64.isEmpty()) {
                    org.primefaces.PrimeFaces.current().ajax().update("formPdfSellos");
                    org.primefaces.PrimeFaces.current().executeScript("abrirVisorPdfSellos();");
                }

            } else {
                archivoListo = false;
                System.out.println("FT::METODO adquirirUsoSello():. " + SUCCESS_CODE
                        + " EN EL ELSE DEL if (SUCCESS_CODE == 200) {");
                respuestavalidarExistenciaSelloUsado = "- No se ha podido asignar los sellos a los pedidos, Verifique si se está duplicando la primera Nota de Pedido";
                generarReporteAuxFalla(respuestavalidarExistenciaSelloUsado);
                if (this.archivoListo && this.pdfBase64 != null && !this.pdfBase64.isEmpty()) {
                    org.primefaces.PrimeFaces.current().ajax().update("formPdfSellos", "formSellos:panelBotonesSellos");
                    org.primefaces.PrimeFaces.current().executeScript("abrirVisorPdfSellos();");
                }
            }

        } else {
            if (!respuestavalidarExistenciaSelloUsado.isEmpty()) {
                System.out.println(
                        "FT::METODO adquirirUsoSello():. FALLA X CONTROL DE EXISTENCIA SELLOS NO EXISTEN EN INVENTARIO"
                                + respuestavalidarExistenciaSelloUsado);
                this.usosellosBeanMensajeError = "Los sellos (" + respuestavalidarExistenciaSelloUsado
                        + ") No existen en el inventario de sellos recibidos en su terminal. REVISE POR FAVOR! ";
                this.dialogo(FacesMessage.SEVERITY_ERROR, this.usosellosBeanMensajeError);
                generarReporteAuxFalla(respuestavalidarExistenciaSelloUsado);
                if (this.archivoListo && this.pdfBase64 != null && !this.pdfBase64.isEmpty()) {
                    org.primefaces.PrimeFaces.current().ajax().update("formPdfSellos", "formSellos:panelBotonesSellos");
                    org.primefaces.PrimeFaces.current().executeScript("abrirVisorPdfSellos();");
                }
            } else {
                this.dialogo(FacesMessage.SEVERITY_WARN,
                        "Los campos comercializadora, terminal, cliente y autotanque son requeridos, por favor complete la información solicitada");
            }
        }
    }

    // FT 2026-02-16 nuevo metodo de control de sellos eliminados de la pantalla en
    // la actualización.
    // los sellos aliminados de la pantalla DEBEN ser actualizados a disponibles en
    // la tabla DetalleTerminalSello
    public String validarEliminacionSellosEnPantalla(UsoSello usoSelloNuevo) {
        String respuesta = "";
        String sellos = "";
        if (usoSelloNuevo.getSello1() != null)// && !usoSelloNuevo
                                              // .getSello1().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[0].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello1().toString() + ";";

        }

        if (usoSelloNuevo.getSello2() != null)// &&
                                              // !selloconcatenado.getSello2().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[1].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello2().toString() + ";";

        }
        if (usoSelloNuevo.getSello3() != null)// &&
                                              // !selloconcatenado.getSello3().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[2].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello3().toString() + ";";

        }
        if (usoSelloNuevo.getSello4() != null)// &&
                                              // !selloconcatenado.getSello4().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[3].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello4().toString() + ";";

        }
        if (usoSelloNuevo.getSello5() != null)// && !usoSelloNuevo
                                              // .getSello5().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[4].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello5().toString() + ";";

        }
        if (usoSelloNuevo.getSello6() != null)// && !usoSelloNuevo
                                              // .getSello6().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[5].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello6().toString() + ";";

        }
        if (usoSelloNuevo.getSello7() != null)// && !usoSelloNuevo
                                              // .getSello7().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[6].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello7().toString() + ";";

        }
        if (usoSelloNuevo.getSello8() != null)// && !usoSelloNuevo
                                              // .getSello8().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[7].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello8().toString() + ";";

        }

        if (usoSelloNuevo.getSello9() != null)// && !usoSelloNuevo
                                              // .getSello9().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[8].trim()))
                                              // {
        {
            sellos = sellos + usoSelloNuevo.getSello9().toString() + ";";

        }

        if (usoSelloNuevo.getSello10() != null)// && !usoSelloNuevo
                                               // .getSello10().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[9].trim()))
                                               // {
        {
            sellos = sellos + usoSelloNuevo.getSello10().toString() + ";";

        }

        if (usoSelloNuevo.getSello11() != null)// && !usoSelloNuevo
                                               // .getSello11().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[10].trim()))
                                               // {
        {
            sellos = sellos + usoSelloNuevo.getSello11().toString() + ";";

        }

        if (usoSelloNuevo.getSello12() != null)// && !usoSelloNuevo
                                               // .getSello12().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[11].trim()))
                                               // {
        {
            sellos = sellos + usoSelloNuevo.getSello12().toString() + ";";

        }
        if (usoSelloNuevo.getSello13() != null)// && !usoSelloNuevo
                                               // .getSello13().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[12].trim()))
                                               // {
        {
            sellos = sellos + usoSelloNuevo.getSello13().toString() + ";";

        }
        if (usoSelloNuevo.getSello14() != null)// && !usoSelloNuevo
                                               // .getSello14().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[13].trim()))
                                               // {
        {
            sellos = sellos + usoSelloNuevo.getSello14().toString() + ";";

        }
        if (usoSelloNuevo.getSello15() != null) // && !usoSelloNuevo
                                                // .getSello15().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[14].trim()))
                                                // {
        {
            sellos = sellos + usoSelloNuevo.getSello15().toString() + ";";

        }
        if (usoSelloNuevo.getSello16() != null)// && !usoSelloNuevo
                                               // .getSello16().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[15].trim()))
                                               // {
        {
            sellos = sellos + usoSelloNuevo.getSello16().toString() + ";";

        }
        listaEnvioUsoSellos = new ArrayList<>();

        respuesta = usoSellosServicio.HabilitarSellosEnInventario(codComer, codTerminal, sellos);

        return respuesta;

    }

    // FT 2025-07-25 nuevo metodo de control de existencia
    public String validarExistenciaSelloUsado(String codComer, String codTerminal, UsoSello selloconcatenado) {
        String respuesta = "";
        String sellos = "";
        if (selloconcatenado.getSello1() != null
                && !selloconcatenado.getSello1().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[0].trim())) {

            sellos = sellos + selloconcatenado.getSello1().toString() + ";";

        }

        if (selloconcatenado.getSello2() != null
                && !selloconcatenado.getSello2().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[1].trim())) {

            sellos = sellos + selloconcatenado.getSello2().toString() + ";";

        }
        if (selloconcatenado.getSello3() != null
                && !selloconcatenado.getSello3().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[2].trim())) {

            sellos = sellos + selloconcatenado.getSello3().toString() + ";";

        }
        if (selloconcatenado.getSello4() != null
                && !selloconcatenado.getSello4().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[3].trim())) {

            sellos = sellos + selloconcatenado.getSello4().toString() + ";";

        }
        if (selloconcatenado.getSello5() != null
                && !selloconcatenado.getSello5().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[4].trim())) {

            sellos = sellos + selloconcatenado.getSello5().toString() + ";";

        }
        if (selloconcatenado.getSello6() != null
                && !selloconcatenado.getSello6().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[5].trim())) {

            sellos = sellos + selloconcatenado.getSello6().toString() + ";";

        }
        if (selloconcatenado.getSello7() != null
                && !selloconcatenado.getSello7().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[6].trim())) {

            sellos = sellos + selloconcatenado.getSello7().toString() + ";";

        }
        if (selloconcatenado.getSello8() != null
                && !selloconcatenado.getSello8().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[7].trim())) {

            sellos = sellos + selloconcatenado.getSello8().toString() + ";";

        }

        if (selloconcatenado.getSello9() != null
                && !selloconcatenado.getSello9().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[8].trim())) {

            sellos = sellos + selloconcatenado.getSello9().toString() + ";";

        }

        if (selloconcatenado.getSello10() != null
                && !selloconcatenado.getSello10().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[9].trim())) {

            sellos = sellos + selloconcatenado.getSello10().toString() + ";";

        }

        if (selloconcatenado.getSello11() != null
                && !selloconcatenado.getSello11().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[10].trim())) {

            sellos = sellos + selloconcatenado.getSello11().toString() + ";";

        }

        if (selloconcatenado.getSello12() != null
                && !selloconcatenado.getSello12().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[11].trim())) {

            sellos = sellos + selloconcatenado.getSello12().toString() + ";";

        }
        if (selloconcatenado.getSello13() != null
                && !selloconcatenado.getSello13().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[12].trim())) {

            sellos = sellos + selloconcatenado.getSello13().toString() + ";";

        }
        if (selloconcatenado.getSello14() != null
                && !selloconcatenado.getSello14().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[13].trim())) {

            sellos = sellos + selloconcatenado.getSello14().toString() + ";";

        }
        if (selloconcatenado.getSello15() != null
                && !selloconcatenado.getSello15().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[14].trim())) {

            sellos = sellos + selloconcatenado.getSello15().toString() + ";";

        }
        if (selloconcatenado.getSello16() != null
                && !selloconcatenado.getSello16().toString().equalsIgnoreCase(sellosConcatenadosEnEdicion[15].trim())) {

            sellos = sellos + selloconcatenado.getSello16().toString() + ";";

        }
        listaEnvioUsoSellos = new ArrayList<>();
        respuesta = usoSellosServicio.verficarExistenciaSelloEnInventario(codComer, codTerminal, sellos);

        return respuesta;

    }

    public void generarReporteAuxEJEMPLO(EnvioPedido envP) {
        // String path = "C:\\archivos\\Template\\FormatoNotaPedido.jrxml";
        // String subreport = "C:\\archivos\\Template\\notapedido.jrxml";
        String rutaGuardar = Fichero.getCARPETAREPORTES();
        String subreport = Fichero.getCARPETAREPORTES() + "/notapedido.jrxml";
        String path = Fichero.getCARPETAREPORTES() + "/FormatoNotaPedido.jrxml";
        System.out.println("PATH:" + path);
        InputStream file = null;
        try {
            file = new FileInputStream(new File(path));

            JasperReport reporte = JasperCompileManager.compileReport(file);
            JasperReport subreporte = JasperCompileManager.compileReport(subreport);
            BufferedImage image = ImageIO.read(new File(Fichero.getCARPETAREPORTES() + "/logo"
                    + envP.getNotapedido().getNotapedidoPK().getCodigocomercializadora() + ".jpeg"));
            // BufferedImage image = ImageIO.read(new
            // File("C:\\archivos\\Template\\logo.jpg"));
            Map parametro = new HashMap();

            parametro.put("subReporte", subreporte);
            parametro.put("codComer", envP.getNotapedido().getNotapedidoPK().getCodigocomercializadora());
            parametro.put("numeroNotaPedido", envP.getNotapedido().getNotapedidoPK().getNumero());
            parametro.put("logo", image);

            // System.out.println("PARAMETROS: " + parametro);
            Connection conexion = conexionJasperBD();

            // System.out.println("CONEXIÓN: " + conexion);
            JasperPrint print = JasperFillManager.fillReport(reporte, parametro, conexion);

            // File directory = new File("C:\\Archivos");
            File directory = new File(rutaGuardar);
            String nombreDocumento = "reporteNotaPedido";

            File pdf = File.createTempFile(nombreDocumento + "_", ".pdf", directory);
            JasperExportManager.exportReportToPdfStream(print, new FileOutputStream(pdf));
            File initialFile = new File(pdf.getAbsolutePath());
            InputStream targetStream = new FileInputStream(initialFile);
            // pdfStream = new DefaultStreamedContent();
            pdfStream = new DefaultStreamedContent(targetStream, "application/pdf",
                    nombreDocumento + envP.getNotapedido().getNotapedidoPK().getNumero() + ".pdf");
            // DefaultStreamedContent.builder().contentType("application/pdf").name(nombreDocumento
            // + ".pdf").stream(() -> new FileInputStream(targetStream)).build();
            System.err.print(pdf.getAbsolutePath());
            System.out.println(pdf.getAbsolutePath());
        } catch (Exception ex) {
            // ex.printStackTrace();
            System.out.println("Excepcion: " + ex);
        }
    }

    // CODIGO PARA LA IMPRESION DE USOSELLOS EN JASPER
    public void generarReporteAux(EnvioUsoSello unUsoSello) {
        this.rutaPdfGenerado = null;
        this.pdfStream = null;
        this.pdfBase64 = null;
        this.archivoListo = false;

        // String path = "C:\\archivos\\Template\\notapedido.jrxml";
        String rutaGuardar = Fichero.getCARPETAREPORTES();
        File archivoJrxml = new File(rutaGuardar, "usosellosinbdd.jrxml");
        if (!archivoJrxml.exists() && Fichero.getRUTAREPORTE() != null && !Fichero.getRUTAREPORTE().trim().isEmpty()) {
            File alternativo = new File(Fichero.getRUTAREPORTE().trim(), "usosellosinbdd.jrxml");
            if (alternativo.exists()) {
                rutaGuardar = Fichero.getRUTAREPORTE().trim();
                archivoJrxml = alternativo;
            }
        }
        String path = archivoJrxml.getAbsolutePath();
        String prefijo = "";
        System.out.println("FT:: metodo.generarReporte PATH:" + path);
        String sellosConcatenadosParaImpresion = "";
        String[] sellosSeparados = (unUsoSello.getSelloconcatenado() != null)
                ? unUsoSello.getSelloconcatenado().split(";")
                : new String[0];

        String codComerPdf = unUsoSello.getCodigocomercializadora() != null
                ? unUsoSello.getCodigocomercializadora()
                : "";
        switch (codComerPdf) {
            case "0095":
                prefijo = "PR";
                break;
            case "0008":
                prefijo = "PR";
                break;
            default:
                prefijo = "";
        }
        System.out.println("FT::. sellosSeparados" + sellosSeparados);
        for (String sello : sellosSeparados) {
            if (sello != null && !sello.trim().isEmpty()) {
                sellosConcatenadosParaImpresion = sellosConcatenadosParaImpresion + prefijo + sello.trim() + "\n";
            }
        }

        try (InputStream file = new FileInputStream(archivoJrxml)) {
            JasperReport reporte = JasperCompileManager.compileReport(file);
            File archivoLogo = new File(rutaGuardar, "logo" + codComerPdf + ".jpeg");
            BufferedImage image = archivoLogo.exists() ? ImageIO.read(archivoLogo) : null;
            Map parametro = new HashMap();

            parametro.put("sellos", sellosConcatenadosParaImpresion);
            parametro.put("actorcomercial", unUsoSello.getNombrecliente() + "\n" + unUsoSello.getPlaca() + "\n"
                    + unUsoSello.getNombreconductor());
            parametro.put("logo", image);

            JRDataSource conexion = new JREmptyDataSource();
            JasperPrint print = JasperFillManager.fillReport(reporte, parametro, conexion);

            File directory = new File(rutaGuardar);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            String nombreDocumento = "SellosUsados";
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String fechaArchivo = sdf.format(new Date());

            File pdf = File.createTempFile(nombreDocumento + "_" + fechaArchivo + "_", ".pdf", directory);
            try (FileOutputStream fos = new FileOutputStream(pdf)) {
                JasperExportManager.exportReportToPdfStream(print, fos);
            }
            byte[] pdfBytes = java.nio.file.Files.readAllBytes(pdf.toPath());
            this.rutaPdfGenerado = pdf.getAbsolutePath();
            this.pdfBase64 = java.util.Base64.getEncoder().encodeToString(pdfBytes);
            this.archivoListo = true;
            pdfStream = new DefaultStreamedContent(new java.io.ByteArrayInputStream(pdfBytes), "application/pdf",
                    nombreDocumento + "_" + fechaArchivo + ".pdf");
            System.out.println("FT::. CREANDO ARCHIVO. " + pdf.getAbsolutePath());

        } catch (Exception ex) {
            this.archivoListo = false;
            this.pdfBase64 = null;
            System.out.println("Excepcion: " + ex);
        }
    }

    // CODIGO PARA LA IMPRESION DE USOSELLOS EN JASPER
    public void generarReporteAuxFalla(String sellosInvalidos) {
        this.rutaPdfGenerado = null;
        this.pdfStream = null;
        this.pdfBase64 = null;
        this.archivoListo = false;

        String rutaGuardar = Fichero.getCARPETAREPORTES();
        File archivoJrxml = new File(rutaGuardar, "usosellosinbdd.jrxml");
        if (!archivoJrxml.exists() && Fichero.getRUTAREPORTE() != null && !Fichero.getRUTAREPORTE().trim().isEmpty()) {
            File alternativo = new File(Fichero.getRUTAREPORTE().trim(), "usosellosinbdd.jrxml");
            if (alternativo.exists()) {
                rutaGuardar = Fichero.getRUTAREPORTE().trim();
                archivoJrxml = alternativo;
            }
        }
        String path = archivoJrxml.getAbsolutePath();
        System.out.println("FT:: metodo.generarReporte PATH:" + path);
        System.out.println(
                "FT::. METODO generarReporteAuxFalla(String sellosInvalidos)::. sellosInvalidos" + sellosInvalidos);

        String codComerPdf = codComer != null ? codComer : "";
        try (InputStream file = new FileInputStream(archivoJrxml)) {
            JasperReport reporte = JasperCompileManager.compileReport(file);
            File archivoLogo = new File(rutaGuardar, "logo" + codComerPdf + ".jpeg");
            BufferedImage image = archivoLogo.exists() ? ImageIO.read(archivoLogo) : null;
            Map parametro = new HashMap();

            parametro.put("sellos", sellosInvalidos);
            parametro.put("actorcomercial",
                    "REGISTRO NO GRABADO!\nLos sellos de este formulario NO existen en su inventario"
                            + "\nPOR FAVOR, CORRIJA LA INFORMACIÓN");

            if (sellosInvalidos != null && sellosInvalidos.equalsIgnoreCase(
                    "- No se ha podido asignar los sellos a los pedidos, Verifique si se está duplicando la primera Nota de Pedido")) {
                parametro.put("sellos", sellosInvalidos);
                parametro.put("actorcomercial", "REGISTRO NO GRABADO!\n" + sellosInvalidos);
            }

            parametro.put("logo", image);

            JRDataSource conexion = new JREmptyDataSource();
            JasperPrint print = JasperFillManager.fillReport(reporte, parametro, conexion);

            File directory = new File(rutaGuardar);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            String nombreDocumento = "SellosUsados";
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String fechaArchivo = sdf.format(new Date());

            File pdf = File.createTempFile(nombreDocumento + "_" + fechaArchivo + "_", ".pdf", directory);
            try (FileOutputStream fos = new FileOutputStream(pdf)) {
                JasperExportManager.exportReportToPdfStream(print, fos);
            }
            byte[] pdfBytes = java.nio.file.Files.readAllBytes(pdf.toPath());
            this.rutaPdfGenerado = pdf.getAbsolutePath();
            this.pdfBase64 = java.util.Base64.getEncoder().encodeToString(pdfBytes);
            this.archivoListo = true;
            pdfStream = new DefaultStreamedContent(new java.io.ByteArrayInputStream(pdfBytes), "application/pdf",
                    nombreDocumento + "_" + fechaArchivo + ".pdf");
            System.out.println("FT::. CREANDO ARCHIVO. " + pdf.getAbsolutePath());

        } catch (Exception ex) {
            this.archivoListo = false;
            this.pdfBase64 = null;
            System.out.println("Excepcion: " + ex);
        }
    }

    // FINFINFIN CODIGO PARA LA IMPRESION DE USOSELLOS EN JASPER
    public ComercializadoraBean getComercializadora() {
        return comercializadora;
    }

    public void setComercializadora(ComercializadoraBean comercializadora) {
        this.comercializadora = comercializadora;
    }

    public List<ComercializadoraBean> getListaComercializadora() {
        return listaComercializadora;
    }

    public void setListaComercializadora(List<ComercializadoraBean> listaComercializadora) {
        this.listaComercializadora = listaComercializadora;
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public void setTerminal(Terminal terminal) {
        this.terminal = terminal;
    }

    public List<Terminal> getListaTermianles() {
        return listaTermianles;
    }

    public void setListaTermianles(List<Terminal> listaTermianles) {
        this.listaTermianles = listaTermianles;
    }

    public String getCodComer() {
        return codComer;
    }

    public void setCodComer(String codComer) {
        this.codComer = codComer;
    }

    public String getCodTerminal() {
        return codTerminal;
    }

    public void setCodTerminal(String codTerminal) {
        this.codTerminal = codTerminal;
    }

    public Date getFechaInicial() {
        return fechaInicial;
    }

    public void setFechaInicial(Date fechaInicial) {
        this.fechaInicial = fechaInicial;
    }

    public Date getFechaFinal() {
        return fechaFinal;
    }

    public void setFechaFinal(Date fechaFinal) {
        this.fechaFinal = fechaFinal;
    }

    public boolean isMostrarPantallaInicial() {
        return mostrarPantallaInicial;
    }

    public void setMostrarPantallaInicial(boolean mostrarPantallaInicial) {
        this.mostrarPantallaInicial = mostrarPantallaInicial;
    }

    public boolean isMostrarPantallaAsignar() {
        return mostrarPantallaAsignar;
    }

    public void setMostrarPantallaAsignar(boolean mostrarPantallaAsignar) {
        this.mostrarPantallaAsignar = mostrarPantallaAsignar;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<Cliente> getListaClientes() {
        return listaClientes;
    }

    public void setListaClientes(List<Cliente> listaClientes) {
        this.listaClientes = listaClientes;
    }

    public Autotanque getAutotanque() {
        return autotanque;
    }

    public void setAutotanque(Autotanque autotanque) {
        this.autotanque = autotanque;
    }

    public Autotanque getAutotanqueAux() {
        return autotanqueAux;
    }

    public void setAutotanqueAux(Autotanque autotanqueAux) {
        this.autotanqueAux = autotanqueAux;
    }

    public List<Autotanque> getListaAutotanque() {
        return listaAutotanque;
    }

    public void setListaAutotanque(List<Autotanque> listaAutotanque) {
        this.listaAutotanque = listaAutotanque;
    }

    public Conductor getConductor() {
        return conductor;
    }

    public void setConductor(Conductor conductor) {
        this.conductor = conductor;
    }

    public List<Conductor> getListaConductores() {
        return listaConductores;
    }

    public void setListaConductores(List<Conductor> listaConductores) {
        this.listaConductores = listaConductores;
    }

    public String getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(String codCliente) {
        this.codCliente = codCliente;
    }

    public EnvioUsoSello getEnvioUsoSello() {
        return envioUsoSello;
    }

    public void setEnvioUsoSello(EnvioUsoSello envioUsoSello) {
        this.envioUsoSello = envioUsoSello;
    }

    public List<EnvioUsoSello> getListaEnvioUsoSellos() {
        return listaEnvioUsoSellos;
    }

    public void setListaEnvioUsoSellos(List<EnvioUsoSello> listaEnvioUsoSellos) {
        this.listaEnvioUsoSellos = listaEnvioUsoSellos;
    }

    public String getUltimoSello() {
        return ultimoSello;
    }

    public void setUltimoSello(String ultimoSello) {
        this.ultimoSello = ultimoSello;
    }

    public UsoSello getUsoSello() {
        return usoSello;
    }

    public void setUsoSello(UsoSello usoSello) {
        this.usoSello = usoSello;
    }

    public StreamedContent getPdfStream() {
        if (rutaPdfGenerado != null) {
            try {
                File f = new File(rutaPdfGenerado);
                if (f.exists()) {
                    String nombreArchivo = f.getName();
                    if (nombreArchivo == null || !nombreArchivo.toLowerCase().endsWith(".pdf")) {
                        nombreArchivo = "SellosUsados.pdf";
                    }
                    return new DefaultStreamedContent(new FileInputStream(f), "application/pdf", nombreArchivo);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return pdfStream;
    }

    public void setPdfStream(StreamedContent pdfStream) {
        this.pdfStream = pdfStream;
    }

    public EnvioUsoSello editarUsoSello(EnvioUsoSello obj, boolean esEdicion) {

        habilitarComer = false;
        esEdicionGlobal = esEdicion;

        // variable para convertir fecha string en fecha date
        // String fechaTxt = "2025-05-12T21:08:58.299-0500";
        Date fechaVenta;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat fechaUsoFormateado = new SimpleDateFormat("yyyy/MM/dd");

        // variables de la pantalla
        envioUsoSello = obj;
        codComer = envioUsoSello.getCodigocomercializadora();
        codTerminal = envioUsoSello.getCodigoterminal();
        codCliente = envioUsoSello.getCodigocliente();
        // clienteAux = envioUsoSello.getCodigocliente();
        ultimoSello = "";
        listaEnvioUsoSellos = new ArrayList<>();
        fechaUsoSelloString = envioUsoSello.getFecha();
        usoSello = new UsoSello();
        usoSelloOriginal = new UsoSello();
        try {
            fechaUso = fechaUsoFormateado.parse(envioUsoSello.getFecha());
            // fechaVenta = sdf.parse(envioUsoSello.getFecha().replace("/", "-"));
            // usoSello.setFecha(fechaVenta);
            if (!listaTermianles.isEmpty()) {
                for (int i = 0; i < listaTermianles.size(); i++) {
                    if (listaTermianles.get(i).getCodigo().equals(envioUsoSello.getCodigoterminal())) {
                        this.terminal = listaTermianles.get(i);
                        break;
                    }
                }
            }
            listaClientes = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
            if (!listaClientes.isEmpty()) {
                for (int i = 0; i < listaClientes.size(); i++) {
                    if (listaClientes.get(i).getClientePK().getCodigo().equals(envioUsoSello.getCodigocliente())) {
                        this.cliente = listaClientes.get(i);
                        this.clienteAux = this.cliente;
                        break;
                    }
                }
            }

            if (!listaAutotanque.isEmpty()) {
                for (int i = 0; i < listaAutotanque.size(); i++) {
                    if (listaAutotanque.get(i).getPlaca().equals(envioUsoSello.getPlaca())) {
                        this.autotanque = listaAutotanque.get(i);
                        break;
                    }
                }
            }
            //
            sellosConcatenados = envioUsoSello.getSelloconcatenado().split(";");
            sellosConcatenadosEnEdicion = new String[16];
            Arrays.fill(sellosConcatenadosEnEdicion, "");
            for (int i = 0; i < sellosConcatenados.length; i++) {
                sellosConcatenadosEnEdicion[i] = sellosConcatenados[i];
            }
            // sellosConcatenadosEnEdicion=envioUsoSello.getSelloconcatenado().split(";");
            pedidosConcatenados = envioUsoSello.getNpconcatenada().split(";");
            for (int i = 0; i < pedidosConcatenados.length; i++) {
                switch (i) {
                    case 0:
                        usoSello.setNp1(pedidosConcatenados[0].trim());
                        break;
                    case 1:
                        usoSello.setNp2(pedidosConcatenados[1].trim());
                        break;
                    case 2:
                        usoSello.setNp3(pedidosConcatenados[2].trim());
                        break;
                    case 3:
                        usoSello.setNp4(pedidosConcatenados[3].trim());
                        break;
                    case 4:
                        usoSello.setNp5(pedidosConcatenados[4].trim());
                        break;
                    case 5:
                        usoSello.setNp6(pedidosConcatenados[5].trim());
                        break;
                    default:
                        throw new AssertionError();
                }
            }

            for (int i = 0; i < sellosConcatenados.length; i++) {
                switch (i) {
                    case 0:
                        usoSello.setSello1(new BigInteger(sellosConcatenados[0].trim()));
                        usoSelloOriginal.setSello1(new BigInteger(sellosConcatenados[0].trim()));
                        break;
                    case 1:
                        usoSello.setSello2(new BigInteger(sellosConcatenados[1].trim()));
                        usoSelloOriginal.setSello2(new BigInteger(sellosConcatenados[1].trim()));
                        break;
                    case 2:
                        usoSello.setSello3(new BigInteger(sellosConcatenados[2].trim()));
                        usoSelloOriginal.setSello3(new BigInteger(sellosConcatenados[2].trim()));
                        break;
                    case 3:
                        usoSello.setSello4(new BigInteger(sellosConcatenados[3].trim()));
                        usoSelloOriginal.setSello4(new BigInteger(sellosConcatenados[3].trim()));
                        break;
                    case 4:
                        usoSello.setSello5(new BigInteger(sellosConcatenados[4].trim()));
                        usoSelloOriginal.setSello5(new BigInteger(sellosConcatenados[4].trim()));
                        break;
                    case 5:
                        usoSello.setSello6(new BigInteger(sellosConcatenados[5].trim()));
                        usoSelloOriginal.setSello6(new BigInteger(sellosConcatenados[5].trim()));
                        break;
                    case 6:
                        usoSello.setSello7(new BigInteger(sellosConcatenados[6].trim()));
                        usoSelloOriginal.setSello7(new BigInteger(sellosConcatenados[6].trim()));
                        break;
                    case 7:
                        usoSello.setSello8(new BigInteger(sellosConcatenados[7].trim()));
                        usoSelloOriginal.setSello8(new BigInteger(sellosConcatenados[7].trim()));
                        break;
                    case 8:
                        usoSello.setSello9(new BigInteger(sellosConcatenados[8].trim()));
                        usoSelloOriginal.setSello9(new BigInteger(sellosConcatenados[8].trim()));
                        break;
                    case 9:
                        usoSello.setSello10(new BigInteger(sellosConcatenados[9].trim()));
                        usoSelloOriginal.setSello10(new BigInteger(sellosConcatenados[9].trim()));
                        break;
                    case 10:
                        usoSello.setSello11(new BigInteger(sellosConcatenados[10].trim()));
                        usoSelloOriginal.setSello11(new BigInteger(sellosConcatenados[10].trim()));
                        break;
                    case 11:
                        usoSello.setSello12(new BigInteger(sellosConcatenados[11].trim()));
                        usoSelloOriginal.setSello12(new BigInteger(sellosConcatenados[11].trim()));
                        break;
                    case 12:
                        usoSello.setSello13(new BigInteger(sellosConcatenados[12].trim()));
                        usoSelloOriginal.setSello13(new BigInteger(sellosConcatenados[12].trim()));
                        break;
                    case 13:
                        usoSello.setSello14(new BigInteger(sellosConcatenados[13].trim()));
                        usoSelloOriginal.setSello14(new BigInteger(sellosConcatenados[13].trim()));
                        break;
                    case 14:
                        usoSello.setSello15(new BigInteger(sellosConcatenados[14].trim()));
                        usoSelloOriginal.setSello15(new BigInteger(sellosConcatenados[14].trim()));
                        break;
                    case 15:
                        usoSello.setSello16(new BigInteger(sellosConcatenados[15].trim()));
                        usoSelloOriginal.setSello16(new BigInteger(sellosConcatenados[15].trim()));
                        break;
                    default:
                        throw new AssertionError();
                }
            }

            // adquirirUsoSello(!esEdicion);
            mostrarPantallaAsignar = true;
            mostrarPantallaInicial = false;
            // usoSelloOriginal = usoSello;
        } catch (Throwable t) {
            System.out.println(
                    "FT::. editarUsoSello(EnvioUsoSello obj, boolean esEdicion)-ERROR CAPTURADO. " + t.getMessage());
        }
        return envioUsoSello;
    }

    public void cambiarUltimosello(String ultimoSelloEscrito) {

        this.ultimoSello = ultimoSelloEscrito;

    }

    public void todosCli() {
        if (todosClientes) {
            listaClientes = new ArrayList<>();
            listaClientes = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
        } else {
            seleccionarTerminal(2);
        }
    }

    public boolean isTodosClientes() {
        return todosClientes;
    }

    public void setTodosClientes(boolean todosClientes) {
        this.todosClientes = todosClientes;
    }

    public boolean isArchivoListo() {
        return archivoListo;
    }

    public void setArchivoListo(boolean archivoListo) {
        this.archivoListo = archivoListo;
    }

    public StreamedContent getPdfStream1() {
        System.out.println("FT:: ENTRA EN METODO StreamedContent getPdfStream()");
        if (!archivoListo || rutaPdfGenerado == null) {
            System.out.println(
                    "FT:: DENTRO DEL METODO StreamedContent getPdfStream() DENTRO DEL NULL NO HAY ARCHIVO ( if (!archivoListo || rutaPdfGenerado == null) )");
            return null;
        }

        try {
            System.out.println("FT:: DENTRO DEL METODO StreamedContent getPdfStream();." + rutaPdfGenerado);
            InputStream stream = new FileInputStream(rutaPdfGenerado);
            return DefaultStreamedContent.builder()
                    .name("SellosUsados.pdf")
                    .contentType("application/pdf")
                    .stream(() -> stream)
                    .build();
        } catch (FileNotFoundException e) {
            System.out.println("FT:: DENTRO DEL METODO ERROR CAPTURADO;." + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public void prepararDescarga() {
        // Este método solo sirve para que p:fileDownload se dispare con remoteCommand
    }

    public String getUsosellosBeanMensajeError() {
        return usosellosBeanMensajeError;
    }

    public void setUsosellosBeanMensajeError(String usosellosBeanMensajeError) {
        this.usosellosBeanMensajeError = usosellosBeanMensajeError;
    }

    public Date getFechaUso() {
        return fechaUso;
    }

    public void setFechaUso(Date fechaUso) {
        this.fechaUso = fechaUso;
    }

    /*
     * Titulo del modal cuando se abre desde prepedidosolicitud_1
     */
    private String tituloDialogo;

    private ec.com.infinityone.modelo.PrepedidoSolicitud prepedidoActual;

    public ec.com.infinityone.modelo.PrepedidoSolicitud getPrepedidoActual() {
        return prepedidoActual;
    }

    public void setPrepedidoActual(ec.com.infinityone.modelo.PrepedidoSolicitud prepedidoActual) {
        this.prepedidoActual = prepedidoActual;
    }

    /**
     * Imprime o prepara el PDF de sellos para un prepedido que ya tiene sellos
     * asignados.
     */
    public void imprimirSellosActual() {
        imprimirSellos(this.prepedidoActual);
    }

    public void imprimirSellos(ec.com.infinityone.modelo.PrepedidoSolicitud ps) {
        this.rutaPdfGenerado = null;
        this.pdfStream = null;
        if (ps == null) {
            return;
        }
        try {
            if (ps.getRutaPdfSellos() != null && !ps.getRutaPdfSellos().isEmpty()) {
                java.io.File f = new java.io.File(ps.getRutaPdfSellos());
                if (f.exists()) {
                    this.rutaPdfGenerado = ps.getRutaPdfSellos();
                    String nombreArchivo = f.getName();
                    if (nombreArchivo == null || !nombreArchivo.toLowerCase().endsWith(".pdf")) {
                        nombreArchivo = "SellosUsados.pdf";
                    }
                    this.pdfStream = new DefaultStreamedContent(new FileInputStream(f), "application/pdf",
                            nombreArchivo);
                    return;
                }
            }
            if (ps.getEnvioUsoSello() != null) {
                generarReporteAux(ps.getEnvioUsoSello());
                if (this.rutaPdfGenerado != null) {
                    ps.setRutaPdfSellos(this.rutaPdfGenerado);
                }
                return;
            }
            if (ps.getPrepedido() != null) {
                EnvioUsoSello fallback = new EnvioUsoSello();
                String cCom = ps.getPrepedido().getPrepedidoPK() != null
                        ? ps.getPrepedido().getPrepedidoPK().getCodigocomercializadora()
                        : (codComer != null ? codComer : "0095");
                fallback.setCodigocomercializadora(cCom);
                String nomCli = ps.getPrepedido().getCodigocliente() != null
                        ? ps.getPrepedido().getCodigocliente().getNombrecomercial()
                        : "";
                fallback.setNombrecliente(nomCli != null ? nomCli : "");
                fallback.setPlaca(
                        ps.getPrepedido().getCodigoautotanque() != null ? ps.getPrepedido().getCodigoautotanque() : "");
                fallback.setNombreconductor(
                        ps.getPrepedido().getCedulaconductor() != null ? ps.getPrepedido().getCedulaconductor() : "");
                fallback.setSelloconcatenado("");
                generarReporteAux(fallback);
                if (this.rutaPdfGenerado != null) {
                    ps.setRutaPdfSellos(this.rutaPdfGenerado);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error al preparar impresión de sellos: " + e.getMessage());
        }
    }

    /**
     * Abre el panel de asignacion de sellos (identico a usosellos.xhtml) para un
     * prepedido de la pantalla prepedidosolicitud_1. Si los sellos ya fueron
     * procesados, carga exactamente la informacion enviada en modo solo lectura.
     */
    public void abrirDesdePrepedido(ec.com.infinityone.modelo.PrepedidoSolicitud ps) {
        this.prepedidoActual = ps;
        asignacion();
        boolean yaProcesado = (ps != null && ps.isSellosProcesados());
        this.soloLecturaSellos = yaProcesado;

        StringBuilder sb = new StringBuilder(
                yaProcesado ? "Entrega de Sellos (Procesado - Solo lectura)" : "Entrega de Sellos");
        if (ps != null && ps.getPrepedido() != null) {
            ec.com.infinityone.modelo.Prepedido pp = ps.getPrepedido();
            if (pp.getPrepedidoPK() != null && pp.getPrepedidoPK().getNumero() != null) {
                sb.append(": Sol ").append(pp.getPrepedidoPK().getNumero());
            }
            if (pp.getCodigocliente() != null && pp.getCodigocliente().getClientePK() != null) {
                sb.append(" | Cliente: ").append(pp.getCodigocliente().getClientePK().getCodigo());
                if (pp.getCodigocliente().getNombrecomercial() != null) {
                    sb.append(" - ").append(pp.getCodigocliente().getNombrecomercial());
                }
            }
            if (pp.getCodigoterminal() != null && pp.getCodigoterminal().getCodigo() != null) {
                sb.append(" | Terminal: ").append(pp.getCodigoterminal().getCodigo());
                if (pp.getCodigoterminal().getNombre() != null) {
                    sb.append(" - ").append(pp.getCodigoterminal().getNombre());
                }
            }
        }
        tituloDialogo = sb.toString();
        precargarDatosPrepedido(ps);

        if (yaProcesado) {
            obtenerAutotanque();
            obtenerConductores();
            cargarDatosSoloLectura(ps);
            return;
        }

        // Al abrir la pantalla de sellos se cargan:
        // 1) ULTIMO SELLO (por comercializadora y terminal del prepedido)
        obtenerUltimoUsoSello();
        // 2) AUTOTANQUES - CONDUCTORES
        obtenerAutotanque();
        obtenerConductores();

        // 3) Precargar números de Nota de Pedido en Solicitudes (np1 .. np6)
        if (ps != null) {
            precargarNotasPedidoEnUsoSello(ps);

            // 4) Si el prepedido ya tiene autotanque asignado, autoseleccionar y calcular
            // sellos
            if (ps.getPrepedido() != null && ps.getPrepedido().getCodigoautotanque() != null
                    && !ps.getPrepedido().getCodigoautotanque().trim().isEmpty() && listaAutotanque != null) {
                String placaBuscada = ps.getPrepedido().getCodigoautotanque().trim();
                for (ec.com.infinityone.modelo.Autotanque at : listaAutotanque) {
                    if (at != null && at.getPlaca() != null && at.getPlaca().equalsIgnoreCase(placaBuscada)) {
                        this.autotanque = at;
                        inicializarValTanques();
                        break;
                    }
                }
            }
        }
    }

    private void precargarNotasPedidoEnUsoSello(ec.com.infinityone.modelo.PrepedidoSolicitud ps) {
        java.util.List<String> nps = new java.util.ArrayList<>();
        if (ps.getDetalle() != null) {
            for (ec.com.infinityone.modelo.Detalleprepedido d : ps.getDetalle()) {
                if (d != null && d.getNumeronp() != null) {
                    String num = d.getNumeronp().trim();
                    if (!num.isEmpty() && !num.equals("0") && !num.equals("00")
                            && !num.equalsIgnoreCase("null") && !nps.contains(num)) {
                        nps.add(num);
                    }
                }
            }
        }
        if (ps.getNumeroNotaPedidoGenerada() != null) {
            String numGen = ps.getNumeroNotaPedidoGenerada().trim();
            if (!numGen.isEmpty() && !numGen.equals("0") && !numGen.equals("00")
                    && !numGen.equalsIgnoreCase("null") && !nps.contains(numGen)) {
                nps.add(numGen);
            }
        }

        if (usoSello == null) {
            usoSello = new ec.com.infinityone.modelo.UsoSello();
        }
        usoSello.setNp1(nps.size() > 0 ? nps.get(0) : "");
        usoSello.setNp2(nps.size() > 1 ? nps.get(1) : "");
        usoSello.setNp3(nps.size() > 2 ? nps.get(2) : "");
        usoSello.setNp4(nps.size() > 3 ? nps.get(3) : "");
        usoSello.setNp5(nps.size() > 4 ? nps.get(4) : "");
        usoSello.setNp6(nps.size() > 5 ? nps.get(5) : "");
    }

    /**
     * Pobla el dialogo con los datos ya guardados del EnvioUsoSello sin recalcular
     * sellos ni permitir edicion.
     */
    private void cargarDatosSoloLectura(ec.com.infinityone.modelo.PrepedidoSolicitud ps) {
        this.usoSello = new ec.com.infinityone.modelo.UsoSello();
        this.ultimoSello = "";
        EnvioUsoSello envio = ps != null ? ps.getEnvioUsoSello() : null;
        if (envio == null) {
            if (ps != null) {
                precargarNotasPedidoEnUsoSello(ps);
            }
            return;
        }

        // 1) Fecha de uso
        if (envio.getFecha() != null && !envio.getFecha().trim().isEmpty()) {
            String fTxt = envio.getFecha().trim();
            if (fTxt.length() >= 10) {
                fTxt = fTxt.substring(0, 10).replace('-', '/');
            }
            try {
                this.fechaUso = new SimpleDateFormat("yyyy/MM/dd").parse(fTxt);
            } catch (Exception ex) {
                // mantiene la fecha por defecto si no es parseable
            }
        }

        // 2) Placa y conductor
        String placaGuardada = envio.getPlaca() != null ? envio.getPlaca().trim() : "";
        Autotanque encontrado = null;
        if (!placaGuardada.isEmpty() && listaAutotanque != null) {
            for (Autotanque at : listaAutotanque) {
                if (at != null && at.getPlaca() != null && at.getPlaca().trim().equalsIgnoreCase(placaGuardada)) {
                    encontrado = at;
                    break;
                }
            }
        }
        if (encontrado != null) {
            this.autotanque = encontrado;
        } else if (!placaGuardada.isEmpty()) {
            Autotanque atTemp = new Autotanque();
            atTemp.setPlaca(placaGuardada);
            Conductor condTemp = new Conductor();
            condTemp.setCedularuc("");
            condTemp.setNombre(envio.getNombreconductor() != null ? envio.getNombreconductor().trim() : "");
            atTemp.setCedularuc(condTemp);
            if (listaAutotanque == null) {
                listaAutotanque = new ArrayList<>();
            }
            listaAutotanque.add(atTemp);
            this.autotanque = atTemp;
        }

        // 2b) Conductor guardado en el UsoSello (puede ser distinto al conductor por
        // defecto del autotanque)
        String nomCondGuardado = envio.getNombreconductor() != null ? envio.getNombreconductor().trim() : "";
        this.cedulaConductorSeleccionado = null;
        if (this.listaConductores == null) {
            this.listaConductores = new ArrayList<>();
        }
        if (!nomCondGuardado.isEmpty()) {
            for (Conductor c : this.listaConductores) {
                if (c != null && c.getNombre() != null && c.getNombre().trim().equalsIgnoreCase(nomCondGuardado)
                        && c.getCedularuc() != null && !c.getCedularuc().trim().isEmpty()) {
                    this.cedulaConductorSeleccionado = c.getCedularuc().trim();
                    break;
                }
            }
            if (this.cedulaConductorSeleccionado == null) {
                Conductor condGuardado = new Conductor();
                condGuardado.setCedularuc(CONDUCTOR_GUARDADO_KEY);
                condGuardado.setNombre(nomCondGuardado);
                condGuardado.setActivo(false);
                this.listaConductores.add(0, condGuardado);
                this.cedulaConductorSeleccionado = CONDUCTOR_GUARDADO_KEY;
            }
        } else {
            seleccionarConductorDeAutotanque();
        }

        // 3) Notas de pedido (np1..np6)
        List<String> nps = new ArrayList<>();
        if (envio.getNp1() != null && !envio.getNp1().trim().isEmpty()
                && !"null".equalsIgnoreCase(envio.getNp1().trim())) {
            nps.add(envio.getNp1().trim());
        }
        if (envio.getNpconcatenada() != null && !envio.getNpconcatenada().trim().isEmpty()) {
            for (String part : envio.getNpconcatenada().split(";")) {
                String p = part.trim();
                if (!p.isEmpty() && !"null".equalsIgnoreCase(p) && !nps.contains(p)) {
                    nps.add(p);
                }
            }
        }
        usoSello.setNp1(nps.size() > 0 ? nps.get(0) : "");
        usoSello.setNp2(nps.size() > 1 ? nps.get(1) : "");
        usoSello.setNp3(nps.size() > 2 ? nps.get(2) : "");
        usoSello.setNp4(nps.size() > 3 ? nps.get(3) : "");
        usoSello.setNp5(nps.size() > 4 ? nps.get(4) : "");
        usoSello.setNp6(nps.size() > 5 ? nps.get(5) : "");

        // 4) Sellos usados (sello1..sello16)
        if (envio.getSelloconcatenado() != null && !envio.getSelloconcatenado().trim().isEmpty()) {
            int idx = 0;
            for (String part : envio.getSelloconcatenado().split(";")) {
                if (idx >= 16) {
                    break;
                }
                String s = part.trim();
                if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) {
                    try {
                        asignarSelloEnIndice(usoSello, idx, new BigInteger(s));
                        idx++;
                    } catch (NumberFormatException nfe) {
                        // ignorar valor no numerico
                    }
                }
            }
        }

        // 5) Comercializadora y Terminal Uso Sellos guardados (si existen)
        if (envio.getCodigocomercializadorausasellos() != null
                && !envio.getCodigocomercializadorausasellos().trim().isEmpty()
                && !"null".equalsIgnoreCase(envio.getCodigocomercializadorausasellos().trim())) {
            this.codComerUsaSellos = envio.getCodigocomercializadorausasellos().trim();
        }
        if (envio.getCodigoterminalusasellos() != null
                && !envio.getCodigoterminalusasellos().trim().isEmpty()
                && !"null".equalsIgnoreCase(envio.getCodigoterminalusasellos().trim())) {
            this.codTerminalUsaSellos = envio.getCodigoterminalusasellos().trim();
        }
    }

    private void asignarSelloEnIndice(UsoSello target, int indice, BigInteger valor) {
        switch (indice) {
            case 0:
                target.setSello1(valor);
                break;
            case 1:
                target.setSello2(valor);
                break;
            case 2:
                target.setSello3(valor);
                break;
            case 3:
                target.setSello4(valor);
                break;
            case 4:
                target.setSello5(valor);
                break;
            case 5:
                target.setSello6(valor);
                break;
            case 6:
                target.setSello7(valor);
                break;
            case 7:
                target.setSello8(valor);
                break;
            case 8:
                target.setSello9(valor);
                break;
            case 9:
                target.setSello10(valor);
                break;
            case 10:
                target.setSello11(valor);
                break;
            case 11:
                target.setSello12(valor);
                break;
            case 12:
                target.setSello13(valor);
                break;
            case 13:
                target.setSello14(valor);
                break;
            case 14:
                target.setSello15(valor);
                break;
            case 15:
                target.setSello16(valor);
                break;
            default:
                break;
        }
    }

    /**
     * Abre el visor modal de PDF usando exactamente la misma logica de
     * imprimirSellos.
     */
    public void abrirVisorPdfDesdeDialogo() {
        if (this.prepedidoActual == null) {
            return;
        }
        try {
            this.rutaPdfGenerado = null;
            this.pdfBase64 = null;
            this.archivoListo = false;
            imprimirSellos(this.prepedidoActual);
            if ((this.pdfBase64 == null || this.pdfBase64.isEmpty())
                    && this.rutaPdfGenerado != null && !this.rutaPdfGenerado.isEmpty()) {
                File f = new File(this.rutaPdfGenerado);
                if (f.exists()) {
                    byte[] pdfBytes = java.nio.file.Files.readAllBytes(f.toPath());
                    this.pdfBase64 = java.util.Base64.getEncoder().encodeToString(pdfBytes);
                    this.archivoListo = true;
                }
            }
            if (this.archivoListo && this.pdfBase64 != null && !this.pdfBase64.isEmpty()) {
                org.primefaces.PrimeFaces.current().ajax().update("formPdfSellos");
                org.primefaces.PrimeFaces.current().executeScript("abrirVisorPdfSellos();");
            } else {
                this.dialogo(FacesMessage.SEVERITY_WARN, "No se pudo generar el PDF de sellos.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error al abrir el PDF de sellos: " + e.getMessage());
        }
    }

    /**
     * Prefija en el combo de conductores el conductor asociado al autotanque
     * seleccionado, permitiendo luego elegir otro de la lista.
     */
    private void seleccionarConductorDeAutotanque() {
        this.cedulaConductorSeleccionado = null;
        if (this.autotanque == null || this.autotanque.getCedularuc() == null) {
            return;
        }
        Conductor condAuto = this.autotanque.getCedularuc();
        String cedAuto = condAuto.getCedularuc() != null ? condAuto.getCedularuc().trim() : "";
        String nomAuto = condAuto.getNombre() != null ? condAuto.getNombre().trim() : "";
        if (this.listaConductores == null) {
            this.listaConductores = new ArrayList<>();
        }
        if (!cedAuto.isEmpty()) {
            for (Conductor c : this.listaConductores) {
                if (c != null && c.getCedularuc() != null && c.getCedularuc().trim().equalsIgnoreCase(cedAuto)) {
                    this.cedulaConductorSeleccionado = c.getCedularuc().trim();
                    return;
                }
            }
            Conductor copia = new Conductor();
            copia.setCedularuc(cedAuto);
            copia.setNombre(nomAuto);
            copia.setActivo(condAuto.getActivo());
            this.listaConductores.add(0, copia);
            this.cedulaConductorSeleccionado = cedAuto;
        } else if (!nomAuto.isEmpty()) {
            for (Conductor c : this.listaConductores) {
                if (c != null && c.getNombre() != null && c.getNombre().trim().equalsIgnoreCase(nomAuto)
                        && c.getCedularuc() != null && !c.getCedularuc().trim().isEmpty()) {
                    this.cedulaConductorSeleccionado = c.getCedularuc().trim();
                    return;
                }
            }
        }
    }

    /**
     * Devuelve el nombre del conductor elegido en el combo (respaldo: el del
     * autotanque).
     */
    private String obtenerNombreConductorSeleccionado() {
        if (this.cedulaConductorSeleccionado != null && !this.cedulaConductorSeleccionado.trim().isEmpty()
                && this.listaConductores != null) {
            String cedBuscada = this.cedulaConductorSeleccionado.trim();
            for (Conductor c : this.listaConductores) {
                if (c != null && c.getCedularuc() != null && c.getCedularuc().trim().equalsIgnoreCase(cedBuscada)) {
                    return c.getNombre() != null ? c.getNombre().trim() : "";
                }
            }
        }
        if (this.autotanque != null && this.autotanque.getCedularuc() != null
                && this.autotanque.getCedularuc().getNombre() != null) {
            return this.autotanque.getCedularuc().getNombre().trim();
        }
        return "";
    }

    public String formatearEtiquetaConductor(Conductor c) {
        if (c == null) {
            return "";
        }
        String ced = c.getCedularuc() != null ? c.getCedularuc().trim() : "";
        String nom = c.getNombre() != null ? c.getNombre().trim() : "";
        if (!ced.isEmpty() && !CONDUCTOR_GUARDADO_KEY.equals(ced) && !nom.isEmpty()) {
            return ced + " - " + nom;
        }
        return !nom.isEmpty() ? nom : ced;
    }

    public String getCedulaConductorSeleccionado() {
        return cedulaConductorSeleccionado;
    }

    public void setCedulaConductorSeleccionado(String cedulaConductorSeleccionado) {
        this.cedulaConductorSeleccionado = cedulaConductorSeleccionado;
    }

    /**
     * Cuando una solicitud NPB (Banco) no tenia numeronp en detalleprepedido ("0"),
     * al procesar sus sellos se persiste np1 en detalleprepedido.numeronp
     * (conservando notapedidobco = true). Asi al recargar la pantalla el cruce con
     * usosello es 100% exacto por numero de NP y nunca marca como SEL a un NPB sin
     * sellos.
     */
    private void vincularNpEnDetallePrepedidoSiFalta(String np1) {
        try {
            if (np1 == null || np1.trim().isEmpty() || "0".equals(np1.trim())
                    || this.prepedidoActual == null
                    || !this.prepedidoActual.isGeneradaNpBanco()
                    || this.prepedidoActual.getPrepedido() == null
                    || this.prepedidoActual.getPrepedido().getPrepedidoPK() == null
                    || this.prepedidoActual.getDetalle() == null) {
                return;
            }
            String np1Trim = np1.trim();
            ec.com.infinityone.modelo.PrepedidoPK prePk = this.prepedidoActual.getPrepedido().getPrepedidoPK();
            String usuarioAct = (dataUser != null && dataUser.getUser() != null
                    && dataUser.getUser().getNombrever() != null)
                            ? dataUser.getUser().getNombrever()
                            : "ADMIN";

            for (ec.com.infinityone.modelo.Detalleprepedido detalle : this.prepedidoActual.getDetalle()) {
                if (detalle == null || detalle.getProducto() == null || detalle.getProducto().getCodigo() == null) {
                    continue;
                }
                if (Boolean.FALSE.equals(detalle.getActivo())) {
                    continue;
                }
                if (detalle.getVolumennaturalautorizado() == null
                        || detalle.getVolumennaturalautorizado().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                String actualNp = detalle.getNumeronp() != null ? detalle.getNumeronp().trim() : "";
                if (!actualNp.isEmpty() && !"0".equals(actualNp) && !"00".equals(actualNp)
                        && !"null".equalsIgnoreCase(actualNp)) {
                    continue; // ya tiene numeronp (caso NPI)
                }

                String codigoMedida = "01";
                if (detalle.getDetalleprepedidoPK() != null
                        && detalle.getDetalleprepedidoPK().getCodigomedida() != null) {
                    codigoMedida = detalle.getDetalleprepedidoPK().getCodigomedida().trim();
                }

                JSONObject jsonPayload = new JSONObject();
                JSONObject pkJson = new JSONObject();
                pkJson.put("codigoabastecedora", prePk.getCodigoabastecedora().trim());
                pkJson.put("codigocomercializadora", prePk.getCodigocomercializadora().trim());
                pkJson.put("numero", prePk.getNumero().trim());
                pkJson.put("codigoproducto", detalle.getProducto().getCodigo().trim());
                pkJson.put("codigomedida", codigoMedida);
                jsonPayload.put("detalleprepedidoPK", pkJson);

                jsonPayload.put("volumennaturalrequerido",
                        detalle.getVolumennaturalrequerido() != null ? detalle.getVolumennaturalrequerido()
                                : BigDecimal.ZERO);
                jsonPayload.put("volumennaturalautorizado",
                        detalle.getVolumennaturalautorizado() != null ? detalle.getVolumennaturalautorizado()
                                : BigDecimal.ZERO);
                jsonPayload.put("usuarioactual",
                        (detalle.getUsuarioactual() != null && !detalle.getUsuarioactual().trim().isEmpty())
                                ? detalle.getUsuarioactual().trim()
                                : usuarioAct);

                jsonPayload.put("selloinicial", detalle.getSelloinicial() != null ? detalle.getSelloinicial() : 0);
                jsonPayload.put("sellofinal", detalle.getSellofinal() != null ? detalle.getSellofinal() : 0);
                jsonPayload.put("compartimento1",
                        detalle.getCompartimento1() != null ? detalle.getCompartimento1() : BigDecimal.ZERO);
                jsonPayload.put("compartimento2",
                        detalle.getCompartimento2() != null ? detalle.getCompartimento2() : BigDecimal.ZERO);
                jsonPayload.put("compartimento3",
                        detalle.getCompartimento3() != null ? detalle.getCompartimento3() : BigDecimal.ZERO);
                jsonPayload.put("compartimento4",
                        detalle.getCompartimento4() != null ? detalle.getCompartimento4() : BigDecimal.ZERO);
                jsonPayload.put("compartimento5",
                        detalle.getCompartimento5() != null ? detalle.getCompartimento5() : BigDecimal.ZERO);
                jsonPayload.put("compartimento6",
                        detalle.getCompartimento6() != null ? detalle.getCompartimento6() : BigDecimal.ZERO);
                jsonPayload.put("compartimento7",
                        detalle.getCompartimento7() != null ? detalle.getCompartimento7() : BigDecimal.ZERO);
                jsonPayload.put("compartimento8",
                        detalle.getCompartimento8() != null ? detalle.getCompartimento8() : BigDecimal.ZERO);
                jsonPayload.put("compartimento9",
                        detalle.getCompartimento9() != null ? detalle.getCompartimento9() : BigDecimal.ZERO);
                jsonPayload.put("compartimento10",
                        detalle.getCompartimento10() != null ? detalle.getCompartimento10() : BigDecimal.ZERO);

                JSONObject medidaJson = new JSONObject();
                medidaJson.put("codigo", codigoMedida);
                jsonPayload.put("medida", medidaJson);

                JSONObject productoJson = new JSONObject();
                productoJson.put("codigo", detalle.getProducto().getCodigo().trim());
                JSONObject areaMercadeoJson = new JSONObject();
                areaMercadeoJson.put("codigo", "01");
                productoJson.put("codigoareamercadeo", areaMercadeoJson);
                jsonPayload.put("producto", productoJson);

                jsonPayload.put("activo", detalle.getActivo() != null ? detalle.getActivo() : true);
                if (detalle.getNotapedidobco() != null) {
                    jsonPayload.put("notapedidobco", detalle.getNotapedidobco());
                }
                if (detalle.getAutorizado() != null) {
                    jsonPayload.put("autorizado", detalle.getAutorizado());
                }
                jsonPayload.put("numeronp", np1Trim);

                String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                        + "ec.com.infinity.modelo.detalleprepedido/porId";
                HttpURLConnection conn = (HttpURLConnection) new URL(direcc).openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-type", "application/json; charset=UTF-8");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                try (java.io.OutputStreamWriter out = new java.io.OutputStreamWriter(conn.getOutputStream(), "UTF-8")) {
                    out.write(jsonPayload.toString());
                    out.flush();
                }
                int code = conn.getResponseCode();
                if (code == 200 || code == 204) {
                    detalle.setNumeronp(np1Trim);
                    this.prepedidoActual.setNumeroNotaPedidoGenerada(np1Trim);
                } else {
                    System.out.println("FT:: vincularNpEnDetallePrepedidoSiFalta HTTP " + code);
                }
                conn.disconnect();
            }
        } catch (Exception ex) {
            System.out.println("FT:: Error vinculando NP de sellos al detalleprepedido: " + ex.getMessage());
        }
    }

    public String getConductorDisplay() {
        if (autotanque == null || autotanque.getCedularuc() == null) {
            return "";
        }
        String ced = autotanque.getCedularuc().getCedularuc();
        String nom = autotanque.getCedularuc().getNombre();
        boolean tieneCed = ced != null && !ced.trim().isEmpty();
        boolean tieneNom = nom != null && !nom.trim().isEmpty();
        if (tieneCed && tieneNom) {
            return ced.trim() + " - " + nom.trim();
        }
        if (tieneNom) {
            return nom.trim();
        }
        return tieneCed ? ced.trim() : "";
    }

    public void setConductorDisplay(String ignored) {
        // solo lectura en pantalla
    }

    public boolean isSoloLecturaSellos() {
        return soloLecturaSellos;
    }

    public String getPdfBase64() {
        return pdfBase64;
    }

    /**
     * Como el modal ya no muestra comercializadora, terminal ni cliente, se
     * cargan internamente desde el prepedido (los usa adquirirUsoSello y la
     * busqueda del ultimo sello).
     */
    private void precargarDatosPrepedido(ec.com.infinityone.modelo.PrepedidoSolicitud ps) {
        if (ps == null || ps.getPrepedido() == null) {
            return;
        }
        if (listaComercializadora == null || listaComercializadora.isEmpty()) {
            listaComercializadora = comerServicio.obtenerComercializadorasActivas();
        }
        if (listaTermianles == null || listaTermianles.isEmpty()) {
            obtenerTerminales();
        }
        ec.com.infinityone.modelo.Prepedido pp = ps.getPrepedido();

        String cCom = null;
        if (pp.getPrepedidoPK() != null) {
            cCom = pp.getPrepedidoPK().getCodigocomercializadora();
        }
        if ((cCom == null || cCom.isEmpty()) && pp.getComercializadora() != null) {
            cCom = pp.getComercializadora().getCodigo();
        }
        if (cCom != null && !cCom.isEmpty()) {
            codComer = cCom;
            codComerUsaSellos = cCom.trim();
            if (listaComercializadora != null) {
                for (ComercializadoraBean c : listaComercializadora) {
                    if (c != null && cCom.equals(c.getCodigo())) {
                        comercializadora = c;
                        break;
                    }
                }
            }
        }

        if (pp.getCodigoterminal() != null && pp.getCodigoterminal().getCodigo() != null) {
            codTerminal = pp.getCodigoterminal().getCodigo();
            codTerminalUsaSellos = codTerminal.trim();
            if (listaTermianles != null) {
                for (Terminal t : listaTermianles) {
                    if (t != null && codTerminal.equals(t.getCodigo())) {
                        terminal = t;
                        break;
                    }
                }
            }
        }

        if (pp.getCodigocliente() != null && pp.getCodigocliente().getClientePK() != null) {
            codCliente = pp.getCodigocliente().getClientePK().getCodigo();
            Cliente cli = pp.getCodigocliente();
            try {
                List<Cliente> clientes = clienteServicio.obtenerClientesPorComercializadora(codComer);
                if (clientes != null) {
                    for (Cliente c : clientes) {
                        if (c != null && c.getClientePK() != null && codCliente.equals(c.getClientePK().getCodigo())) {
                            cli = c;
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                // se usa el cliente del prepedido
            }
            cliente = cli;
            clienteAux = cli;
        }
    }

    public String getTituloDialogo() {
        return tituloDialogo;
    }

    public void setTituloDialogo(String tituloDialogo) {
        this.tituloDialogo = tituloDialogo;
    }

    public boolean isMostrarColumnasUsaSellos() {
        String codigo = codComer != null ? codComer.trim() : "";
        return "0010".equals(codigo) || "0029".equals(codigo) || "7017".equals(codigo);
    }

    public String getCodComerUsaSellos() {
        return codComerUsaSellos;
    }

    public void setCodComerUsaSellos(String codComerUsaSellos) {
        this.codComerUsaSellos = codComerUsaSellos;
    }

    public String getCodTerminalUsaSellos() {
        return codTerminalUsaSellos;
    }

    public void setCodTerminalUsaSellos(String codTerminalUsaSellos) {
        this.codTerminalUsaSellos = codTerminalUsaSellos;
    }
}
