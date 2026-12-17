/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ec.com.infinityone.bean.pedidosyfacturacion;

import javax.faces.context.FacesContext;
import javax.faces.context.ExternalContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import ec.com.infinityone.serivicio.actorcomercial.ClienteProductoServicio;
import ec.com.infinityone.serivicio.actorcomercial.ClienteServicio;
import ec.com.infinityone.serivicio.actorcomercial.ComercializadoraServicio;
import ec.com.infinityone.servicio.catalogo.BancoServicio;
import ec.com.infinityone.servicio.catalogo.MedidaServicio;
import ec.com.infinityone.servicio.catalogo.TerminalServicio;
import ec.com.infinityone.servicio.pedidosyfacturacion.AsignacionPetroTerminalServicio;
import ec.com.infinityone.modelo.Asignacionpetroterminal;
import ec.com.infinityone.modelo.AsignacionpetroterminalPK;
import ec.com.infinityone.modelo.Abastecedora;
import ec.com.infinityone.modelo.Banco;
import ec.com.infinityone.modelo.Cliente;
import ec.com.infinityone.modelo.Comercializadora;
import ec.com.infinityone.modelo.Detalleprepedido;
import ec.com.infinityone.modelo.DetalleprepedidoPK;
import ec.com.infinityone.modelo.PrepedidoSolicitud;
import ec.com.infinityone.modelo.Formapago;
import ec.com.infinityone.modelo.Medida;
import ec.com.infinityone.modelo.Prepedido;
import ec.com.infinityone.modelo.PrepedidoPK;
import ec.com.infinityone.modelo.Producto;
import ec.com.infinityone.modelo.Terminal;
import ec.com.infinityone.reusable.ReusableBean;
import ec.com.infinityone.bean.actorcomercial.ComercializadoraBean;
import ec.com.infinityone.configuration.Fichero;
import ec.com.infinityone.modelo.ClientePK;
import ec.com.infinityone.modelo.NotaPedidoSOAP;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.view.ViewScoped;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.inject.Named;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;

/**
 *
 * @author HP
 */
@Named("prepedidoSolicitudBean1")
@ViewScoped
public class PrepedidoSolicitudBean1 extends ReusableBean implements Serializable {

    private static final Logger LOG = Logger.getLogger(PrepedidoSolicitudBean1.class.getName());

    /*
     * Variable para renderizar la pantalla
     */
    private boolean mostarPrepedido;
    /*
     * Variable para renderizar la pantalla
     */
    private boolean mostarPantallaInicial;
    /*
     * Variable para acceder a los servicios de Comercialziadora
     */
    @Inject
    private ComercializadoraServicio comerServicio;
    /*
     * Variable para acceder a los servicios de Banco
     */
    @Inject
    private BancoServicio bancoServicio;
    /*
     * Variable para acceder a los servicios de Medida
     */
    @Inject
    private MedidaServicio medidaServicio;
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
     * Variable para acceder a los servicios de Cliente
     */
    @Inject
    private ClienteProductoServicio cliProdServicio;
    @Inject
    private AsignacionPetroTerminalServicio asignacionPetroTerminalServicio;
    @Inject
    private ec.com.infinityone.servicio.pedidosyfacturacion.UsoSellosServicio usoSellosServicio;
    @Inject
    private ec.com.infinityone.servicio.notificacion.ExpoPushService expoPushService;
    /** Código de PYS sin ceros a la izquierda ("002" / "0002" equivalen a "2"). */
    private static final String CODIGO_COMERCIALIZADORA_PYS = "2";
    @Inject
    private ec.com.infinityone.servicio.catalogo.UsuarioServicio usuarioServicioPush;

    private Asignacionpetroterminal asignacionPetroTerminal;
    private BigDecimal adicionalNuevoExt = BigDecimal.ZERO;
    private BigDecimal adicionalNuevoDie = BigDecimal.ZERO;
    private BigDecimal adicionalNuevoSup = BigDecimal.ZERO;
    /*
     * Variable Comercializadora
     */
    private ComercializadoraBean comercializadora;
    /*
     * Variable Comercializadora
     */
    private Terminal terminal;
    /*
     * Variable que almacena el codigo de la comercializadora
     */
    private String codComer;
    /*
     * Variable que almacena el codigo del terminal
     */
    private String codTerminal;
    /*
     * Variable que almacena el codigo del cliente
     */
    private String codCliente;
    /*
     * Variable que almacena el codigo de la abastecedora
     */
    private String codAbas;
    /*
     * Varaible para guardar la codigo del radio button
     */
    private String tipoFecha;
    /**
     * Variable que permite establecer la fecha
     */
    private Date fecha;
    /*
     * Variable para establoecer el valor de oeenpetro
     */
    private String oeenpetro;

    /**
     * Variable para mantener la lista filtrada de prepedidos en la tabla
     */
    private List<PrepedidoSolicitud> filteredListenvNP;
    /*
     * Variable Nota Pedido
     */
    private Prepedido np;
    /*
     * Varibale Nota Pedido PK
     */
    private PrepedidoPK npPK;
    /*
     * Variable que isntacia el modelo PrepedidoPK
     */
    private Detalleprepedido detNP;
    /*
     * Variable para guardar una lista deDeatllesFactura
     */
    private List<Detalleprepedido> listDetNP;
    /*
     * Variable que isntacia el modelo DetalleprepedidoPK
     */
    private DetalleprepedidoPK detNPK;
    /* Detalle fila 1 - EXTRA 9901 */
    private Detalleprepedido detNP1;
    private Medida medida1;
    /* Detalle fila 2 - SUPER 9903 */
    private Detalleprepedido detNP2;
    private Medida medida2;
    /* Detalle fila 3 - DIESEL 9904 */
    private Detalleprepedido detNP3;
    private Medida medida3;
    /*
     * Variable para guardar Nota y Detalle Pedido
     */
    private transient PrepedidoSolicitud envNP;
    private transient ec.com.infinityone.modelo.Detalleprepedido detalleAAutorizar;
    /*
     * Variable para guardar una lista de Nota y Detalle Pedido
     */
    private List<PrepedidoSolicitud> listPrepedido;
    /*
     * Variable Cliente
     */
    private Cliente cliente;
    /*
     * Variable terminal
     */
    private Terminal terminalT;
    /*
     * Variable Banco
     */
    private Banco banco;
    /*
     * Variable Comercializadora
     */
    private Comercializadora comerc;
    /*
     * Variable Abastecedora
     */
    private Abastecedora abas;
    /*
     * Variable para almacenar los datos comercializadora
     */
    private List<ComercializadoraBean> listaComercializadora;
    /*
     * Variable para almacenar los datos comercializadora
     */
    private List<Terminal> listaTermianles;
    /*
     * Variable para almacenar los datos clientes
     */
    private List<Cliente> listaClientes;
    /*
     * Variable Formapago
     */
    private Formapago formap;
    /*
     * Variable fecha venta
     */
    private Date fechaVenta;
    /*
     * Variable fechaDespacho
     */
    private Date fechaDespacho;
    /*
     * Lista de Productos
     */
    private List<Producto> listaProd;
    /*
     * Lista de Bancos
     */
    private List<Banco> listaBancos;
    /*
     * Lista de Medidas
     */
    private List<Medida> listaMedida;
    /*
     * Variable Medida
     */
    private Medida medida;

    /*
     * Variable para reenvÃƒÆ’Ã‚Â­o de orden
     */
    private PrepedidoSolicitud envioPedidoAuxiliar;
    /*
     * Variable para validar si es guardar o editar
     */
    private boolean editarPrepedido;
    /*
     * Variable Producto
     */
    private Producto productoSeleccionado;
    /*
     * Variable Producto
     */
    private List<Producto> listaProductos;
    /*
     * Varible prefijo
     */
    private String prefijo;
    /*
     * Variable numero nota pedido
     */
    private String numeroNotaPedio;
    /*
     * Variable trama grabada en creary enviar de una np usada para envÃƒÆ’Ã‚Â­o a
     * EPP
     */
    private String tramaGrabada;
    /*
     * Variable para establecer la fecha mÃƒÆ’Ã‚Â­nima
     */
    private Date fechaMin;
    /*
     * Vairbale para almacenar el pdf generado
     */
    private StreamedContent pdfStream;
    /*
     * variable para establecer la fecha inicial para la busqueda de notas de pedido
     */
    private Date fechaInicial;
    /*
     * variable para establecer la fecha final para la busqueda de notas de pedido
     */
    private Date fechaFinal;
    /*
     * variable para realizar la anulaciÃƒÆ’Ã‚Â³n de prepedido
     */
    private Prepedido prepedidoAuxiliar;
    /*
     * variable para realizar la anulaciÃƒÆ’Ã‚Â³n de prepedidoPK
     */
    private PrepedidoPK prepedidoAuxiliarPK;

    private boolean todosClientes;

    /*
     * Variable que indica si la terminal seleccionada está cerrada para recibir
     * solicitudes.
     * true = terminal CERRADA (recibirsolicitud=false), false = terminal ABIERTA.
     */
    private boolean terminalCerrada;

    private String nomBanco;

    private String numCuenta;

    private String numCheque;

    /**
     * Constructor por defecto
     */
    public PrepedidoSolicitudBean1() {
    }

    @PostConstruct
    /**
     * Funcion para inicializar variables
     */
    public void init() {
        try {
            reestablecer();
            mostarPrepedido = false;
            mostarPantallaInicial = true;
            cliente = new Cliente();
            obtenerTerminales();
            obtenerComercializadora();
            todosClientes = false;
            asignacionPetroTerminal = new Asignacionpetroterminal();
        } catch (Exception e) {
            mostarPantallaInicial = true;
            mostarPrepedido = false;
            LOG.log(Level.SEVERE, "Error en init de PrepedidoSolicitudBean1: " + e.getMessage(), e);
        }
        // habilitarBusqueda();
    }

    /*
     * Snapshot de los filtros de busqueda. El flujo de creacion (habilitarBusqueda,
     * seleccionarCliente, etc.) los modifica; se restauran al regresar.
     */
    private boolean filtrosGuardados;
    private ComercializadoraBean snapComercializadora;
    private String snapCodComer;
    private String snapCodAbas;
    private String snapCodCliente;
    private String snapCodTerminal;
    private Cliente snapCliente;
    private Terminal snapTerminal;
    private List<Cliente> snapListaClientes;
    private boolean snapTodosClientes;
    private boolean snapTerminalCerrada;
    private Date snapFechaInicial;

    private void guardarFiltrosBusqueda() {
        snapComercializadora = comercializadora;
        snapCodComer = codComer;
        snapCodAbas = codAbas;
        snapCodCliente = codCliente;
        snapCodTerminal = (terminal != null && terminal.getCodigo() != null && !terminal.getCodigo().trim().isEmpty())
                ? terminal.getCodigo()
                : codTerminal;
        snapCliente = cliente;
        snapTerminal = terminal;
        snapListaClientes = listaClientes;
        snapTodosClientes = todosClientes;
        snapTerminalCerrada = terminalCerrada;
        snapFechaInicial = fechaInicial;
        filtrosGuardados = true;
    }

    private void restaurarFiltrosBusqueda() {
        if (!filtrosGuardados) {
            return;
        }
        comercializadora = snapComercializadora;
        codComer = snapCodComer;
        codAbas = snapCodAbas;
        codCliente = snapCodCliente;
        cliente = snapCliente;
        terminal = snapTerminal;
        codTerminal = (snapTerminal != null && snapTerminal.getCodigo() != null
                && !snapTerminal.getCodigo().trim().isEmpty())
                        ? snapTerminal.getCodigo()
                        : snapCodTerminal;
        listaClientes = snapListaClientes;
        todosClientes = snapTodosClientes;
        terminalCerrada = snapTerminalCerrada;
        fechaInicial = snapFechaInicial;
        filtrosGuardados = false;
    }

    public void nuevaPrepedido() {
        guardarFiltrosBusqueda();
        String lastComer = this.codComer;
        String lastCliente = this.codCliente;
        Terminal lastTerminal = this.terminal;
        String lastCodTerminal = (lastTerminal != null && lastTerminal.getCodigo() != null
                && !lastTerminal.getCodigo().trim().isEmpty())
                        ? lastTerminal.getCodigo()
                        : this.codTerminal;

        reestablecer();

        this.codComer = lastComer;
        this.codCliente = lastCliente;
        this.terminal = lastTerminal;
        this.codTerminal = lastCodTerminal;

        habilitarBusqueda(2);
        obtenerBanco();
        obtenerMedida();
        if (habilitarComer) {
            // No resetear si ya habia uno seleccionado en la busqueda
            if (this.codComer == null || this.codComer.trim().isEmpty()) {
                comercializadora = new ComercializadoraBean();
            } else {
                seleccionarComercializdora();
            }
        } else {
            seleccionarComercializdora();
        }

        // Sincronizar terminal y clientes para la pantalla de creacion (busqueda = 2)
        if (this.terminal != null && this.terminal.getCodigo() != null) {
            this.codTerminal = this.terminal.getCodigo();
            seleccionarTerminal(2);
        }

        if (habilitarCli) {
            // Si ya teniamos un cliente en la busqueda, mantenerlo para la creacion
            if (this.codCliente == null || this.codCliente.trim().isEmpty()) {
                cliente = new Cliente();
                // NO borrar codTerminal aqui, la terminal debe mantenerse intacta
                codCliente = "";
                listaProductos = new ArrayList<>();
            } else {
                seleccionarCliente();
            }
        } else {
            seleccionarCliente();
        }

        mostarPrepedido = true;
        mostarPantallaInicial = false;
    }

    public void reestablecer() {
        this.adicionalNuevoExt = BigDecimal.ZERO;
        this.adicionalNuevoDie = BigDecimal.ZERO;
        this.adicionalNuevoSup = BigDecimal.ZERO;
        editarPrepedido = false;
        // codComer = "";
        // codTerminal = "";
        // codCliente = "";
        numeroNotaPedio = "";
        tramaGrabada = "";
        codAbas = "";
        tipoFecha = "1";
        prefijo = "";
        nomBanco = "";
        numCuenta = "";
        numCheque = "";
        fecha = new Date();
        oeenpetro = "";
        np = new Prepedido();
        npPK = new PrepedidoPK();
        detNP = new Detalleprepedido();
        detNPK = new DetalleprepedidoPK();
        envNP = new PrepedidoSolicitud();
        prepedidoAuxiliar = new Prepedido();
        prepedidoAuxiliarPK = new PrepedidoPK();
        terminalT = new Terminal();
        banco = new Banco();
        comerc = new Comercializadora();
        abas = new Abastecedora();
        formap = new Formapago();
        if (listPrepedido == null) {
            listPrepedido = new ArrayList<>();
        }
        fechaVenta = new Date();
        fechaMin = new Date();
        productoSeleccionado = new Producto();
        medida = new Medida();
        listaProd = new ArrayList<>();
        listaBancos = new ArrayList<>();
        listaMedida = new ArrayList<>();
        // listaProductos = new ArrayList<>();
        detNP1 = new Detalleprepedido();
        medida1 = new Medida();
        detNP2 = new Detalleprepedido();
        medida2 = new Medida();
        detNP3 = new Detalleprepedido();
        medida3 = new Medida();
    }

    /**
     * Obtiene el prefijo NPE de la comercializadora indicada (necesario para que
     * el número de nota de pedido se genere completo, 8 dígitos).
     */
    private String resolverPrefijoComercializadora(String codigoComer) {
        if (comercializadora != null && comercializadora.getPrefijoNpe() != null
                && !comercializadora.getPrefijoNpe().trim().isEmpty()
                && (codigoComer == null || codigoComer.equals(comercializadora.getCodigo()))) {
            return comercializadora.getPrefijoNpe();
        }
        if (codigoComer != null && listaComercializadora != null) {
            for (ComercializadoraBean c : listaComercializadora) {
                if (c != null && codigoComer.equals(c.getCodigo()) && c.getPrefijoNpe() != null) {
                    return c.getPrefijoNpe();
                }
            }
        }
        return "";
    }

    /**
     * Resuelve si la comercializadora genera pedido directo, en caso de que el JSON
     * retorne null.
     */
    private Boolean resolverGeneraPedidoDirecto(String codigoComer) {
        if (comercializadora != null && comercializadora.getCodigo() != null
                && comercializadora.getCodigo().equals(codigoComer)) {
            return comercializadora.isGenerapedidodirecto();
        }
        if (codigoComer != null && listaComercializadora != null) {
            for (ComercializadoraBean c : listaComercializadora) {
                if (c != null && codigoComer.equals(c.getCodigo())) {
                    return c.isGenerapedidodirecto();
                }
            }
        }
        return false;
    }

    public void obtenerComercializadora() {
        listaComercializadora = new ArrayList<>();
        listaComercializadora = comerServicio.obtenerComercializadorasActivas();
        if (!listaComercializadora.isEmpty()) {
            habilitarBusqueda(1);
        }
    }

    public void obtenerTerminales() {
        listaTermianles = new ArrayList<>();
        listaTermianles = termServicio.obtenerTerminal();
    }

    public void obtenerClientes() {
        listaClientes = new ArrayList<>();
        listaClientes = clienteServicio.obtenerClientes();
    }

    public void obtenerBanco() {
        listaBancos = new ArrayList<>();
        listaBancos = bancoServicio.obtenerBanco();
    }

    public void obtenerMedida() {
        listaMedida = new ArrayList<>();
        listaMedida = medidaServicio.obtenerMedida();
    }

    public void seleccionarComerc(int busqueda) {
        if (comercializadora != null) {
            codComer = comercializadora.getCodigo();
            codAbas = comercializadora.getAbastecedora();
            listaClientes = new ArrayList<>();
            if (busqueda == 1) {
                listaClientes = clienteServicio.obtenerClientesPorComercializadora(codComer);
            } else {
                listaClientes = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
            }
        }
    }

    public void seleccionarComercializdora() {
        if (comercializadora != null) {
            if (comercializadora.getActivo().equals("S")) {
                prefijo = comercializadora.getPrefijoNpe();
                codComer = comercializadora.getCodigo();
                codAbas = comercializadora.getAbastecedora();
                abas.setCodigo(codAbas);
                comerc.setCodigo(codComer);
                comerc.setClavewsepp(comercializadora.getClaveWsepp());
                comerc.setEstablecimientofac(comercializadora.getEstabFac());
                comerc.setPuntoventafac(comercializadora.getPvFac());
                npPK.setCodigoabastecedora(codAbas);
                npPK.setCodigocomercializadora(codComer);
                np.setPrepedidoPK(npPK);
                np.setAbastecedora(abas);
                np.setComercializadora(comerc);
                detNPK.setCodigoabastecedora(codAbas);
                detNPK.setCodigocomercializadora(codComer);
                detNP.setDetalleprepedidoPK(detNPK);
                if (habilitarComer) {
                    listaClientes = new ArrayList<>();
                    listaClientes = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
                }
                // listaClientes = new ArrayList<>();
                // listaClientes = clienteServicio.obtenerClientesPorComercializadora(codComer);
                // if (dataUser.getUser().getNiveloperacion().equals("usac")) {
                // for (int i = 0; i < listaClientes.size(); i++) {
                // if
                // (listaClientes.get(i).getCodigo().equals(dataUser.getUser().getCodigocliente()))
                // {
                // this.cliente = listaClientes.get(i);
                // }
                // }
                // }
            } else {
                listaClientes = new ArrayList<>();
                this.dialogo(FacesMessage.SEVERITY_ERROR, "LA COMERCIALIZADORA SE ENCUENTRA INACTIVA");
            }
        }
    }

    public void seleccionarTerminal(int busqueda) {
        if (terminal != null) {
            codTerminal = terminal.getCodigo();
            // El converter JSF reconstruye el objeto Terminal pero NO preserva
            // recibirsolicitud.
            // Buscamos el valor correcto en listaTermianles que viene fresco de la BD.
            boolean recibirSolicitudReal = true; // default: abierta
            if (listaTermianles != null) {
                for (Terminal t : listaTermianles) {
                    if (t.getCodigo() != null && t.getCodigo().equals(codTerminal)) {
                        recibirSolicitudReal = t.isRecibirsolicitud();
                        // Actualizamos el objeto terminal para que los getters lo lean correctamente
                        terminal.setRecibirsolicitud(recibirSolicitudReal);
                        break;
                    }
                }
            }
            terminalCerrada = !recibirSolicitudReal;
            System.out.println("FT::seleccionarTerminal - codigo=" + codTerminal
                    + " recibirsolicitud=" + recibirSolicitudReal
                    + " terminalCerrada=" + terminalCerrada);
            List<Cliente> listaClientesAux = new ArrayList<>();
            listaClientes = new ArrayList<>();
            if (busqueda == 1) {
                listaClientesAux = clienteServicio.obtenerClientesPorComercializadora(codComer);
            } else {
                listaClientesAux = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
                todosClientes = false;
            }
            if (listaClientesAux != null) {
                for (int i = 0; i < listaClientesAux.size(); i++) {
                    Cliente cAux = listaClientesAux.get(i);
                    if (cAux != null && cAux.getCodigoterminaldefecto() != null
                            && cAux.getCodigoterminaldefecto().getCodigo() != null
                            && cAux.getCodigoterminaldefecto().getCodigo().equals(codTerminal)) {
                        listaClientes.add(cAux);
                    }
                }
            }
        } else {
            listaClientes = new ArrayList<>();
            if (busqueda == 1) {
                listaClientes = clienteServicio.obtenerClientesPorComercializadora(codComer);
            } else {
                listaClientes = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
            }
        }
    }

    public void seleccCliente(int busqueda) {
        // ABRIR CONTROL COORDINANDO CON PYS boolean pysGDValido = false;
        boolean pysGDValido = true;
        if (cliente != null) {
            if ("0002".equalsIgnoreCase(codComer)) {

                if ("03".equalsIgnoreCase(cliente.getCodigoformapago().getCodigo())) {

                    if (new Date().before(cliente.getFehavencimientocontrato())) {

                        pysGDValido = true;
                    }
                }
            }

            // if (pysGDValido) {
            if (true) {

                codCliente = cliente.getClientePK().getCodigo();
                for (int i = 0; i < listaTermianles.size(); i++) {
                    if (listaTermianles.get(i).getCodigo().equals(cliente.getCodigoterminaldefecto().getCodigo())) {
                        setTerminal(listaTermianles.get(i)); // usar setter para sincronizar terminalCerrada
                        break;
                    }
                }
            } else {
                this.dialogo(FacesMessage.SEVERITY_FATAL,
                        "Este cliente NO esta autorizado para generar NP. Consulte con el administrador para verificar su condición");
            }
            seleccionarTerminal(busqueda);
        } else {
            codCliente = "";
            seleccionarTerminal(busqueda);
        }

    }

    /**
     * Invocado por el p:toggleSwitch de la vista.
     * Invierte el campo recibirsolicitud de la terminal seleccionada via PUT.
     */
    public void toggleCierreTerminal() {
        if (terminal == null) {
            this.dialogo(FacesMessage.SEVERITY_WARN, "Seleccione una terminal primero.");
            terminalCerrada = false;
            return;
        }
        // terminalCerrada ya fue actualizado por el toggle del switch en la vista.
        // Calculamos el nuevo valor de recibirsolicitud (inverso de terminalCerrada)
        boolean nuevoRecibirSolicitud = !terminalCerrada;
        int httpCode = termServicio.actualizarRecibirSolicitud(terminal, nuevoRecibirSolicitud);
        if (httpCode == 200) {
            terminal.setRecibirsolicitud(nuevoRecibirSolicitud);
            String mensaje = terminal.getNombre() + (nuevoRecibirSolicitud
                    ? " ABIERTA correctamente. Recuerde gestionar los volúmenes asignados por Petroecuador."
                    : " CERRADA correctamente.");
            this.dialogo(FacesMessage.SEVERITY_INFO, mensaje);
        } else {
            // Revertir el switch si falla
            terminalCerrada = !terminalCerrada;
            this.dialogo(FacesMessage.SEVERITY_ERROR,
                    "Error al actualizar el estado de la terminal. Código HTTP: " + httpCode);
        }
    }

    public void seleccionarCliente() {
        boolean pysGDValido = true;
        if (cliente != null) {

            if ("0002".equalsIgnoreCase(codComer)) {

                if ("03".equalsIgnoreCase(cliente.getCodigoformapago().getCodigo())) {

                    if (new Date().after(cliente.getFehavencimientocontrato())) {

                        pysGDValido = false;
                    }
                }
            }

            // if (pysGDValido) {
            if (true) {

                codCliente = cliente.getClientePK().getCodigo();
                listaProductos = new ArrayList<>();
                listaProductos = cliProdServicio.obtenerProductos(codComer, codCliente);
                np.setCodigocliente(cliente);
                if (cliente.getCodigoterminaldefecto() != null) {
                    // for (int i = 0; i < listaTermianles.size(); i++) {
                    // if
                    // (cliente.getCodigoterminaldefecto().equals(listaTermianles.get(i).getCodigo()))
                    // {
                    // terminal = listaTermianles.get(i);
                    // codTerminal = cliente.getCodigoterminaldefecto().getCodigo() + " - " +
                    // cliente.getCodigoterminaldefecto().getNombre();
                    // }
                    // np.setCodigoterminal(cliente.getCodigoterminaldefecto());
                    // }
                }

                if (cliente.getCodigobancodebito() != null) {
                    for (int i = 0; i < listaBancos.size(); i++) {
                        if (listaBancos.get(i).getCodigo().equals(cliente.getCodigobancodebito())) {
                            banco = listaBancos.get(i);
                            np.setCodigobanco(banco);
                        }
                    }
                }

            } else {

                this.dialogo(FacesMessage.SEVERITY_FATAL,
                        "Este cliente NO está autorizado para generar NP. Consulte con el administrador para verificar su condición");

                // nuevaPrepedido();
                listaProductos = new ArrayList<>();
            }

        } else {
            codCliente = "";
            listaProductos = new ArrayList<>();
        }
    }

    public void seleccionarMedida() {
        if (medida != null) {
            detNPK.setCodigomedida(medida.getCodigo());
            detNP.setDetalleprepedidoPK(detNPK);
            detNP.setMedida(medida);
        }
    }

    public void seleccionarBanco() {
        if (banco != null) {
            np.setCodigobanco(banco);
        }
    }

    public void seleccionarProducto() {
        if (productoSeleccionado != null) {
            detNPK.setCodigoproducto(productoSeleccionado.getCodigo());
            detNP.setDetalleprepedidoPK(detNPK);
            detNP.setProducto(productoSeleccionado);
        }
    }

    public void habilitarBusqueda(int busqueda) {
        if (dataUser.getUser() != null) {
            switch (dataUser.getUser().getNiveloperacion()) {
                case "cero":
                    habilitarComer = true;
                    habilitarCli = true;
                    habilitarTerminal = true;
                    terminal = new Terminal();
                    break;
                case "adco":
                    habilitarComer = false;
                    habilitarCli = true;
                    habilitarTerminal = true;
                    for (int i = 0; i < listaComercializadora.size(); i++) {
                        if (listaComercializadora.get(i).getCodigo()
                                .equals(dataUser.getUser().getCodigocomercializadora())) {
                            this.comercializadora = listaComercializadora.get(i);
                        }
                    }
                    seleccionarComerc(busqueda);
                    // listaClientes =
                    // clienteServicio.obtenerClientesPorComercializadora(comercializadora.getCodigo());
                    break;
                case "usac":
                    habilitarComer = false;
                    habilitarCli = false;
                    habilitarTerminal = false;
                    for (int i = 0; i < listaComercializadora.size(); i++) {
                        if (listaComercializadora.get(i).getCodigo()
                                .equals(dataUser.getUser().getCodigocomercializadora())) {
                            this.comercializadora = listaComercializadora.get(i);
                        }

                    }
                    if (comercializadora.getCodigo() != null) {
                        seleccionarComerc(busqueda);
                        listaClientes = clienteServicio
                                .obtenerClientesPorComercializadoraActiva(comercializadora.getCodigo());
                        for (int i = 0; i < listaClientes.size(); i++) {
                            if (listaClientes.get(i).getClientePK().getCodigo()
                                    .equals(dataUser.getUser().getCodigocliente())) {
                                this.cliente = listaClientes.get(i);
                                break;
                            }
                        }
                    } else {
                        this.dialogo(FacesMessage.SEVERITY_FATAL, "La comercializadora se encuentra deshabilitada");
                    }
                    seleccionarCliente();

                    for (int i = 0; i < listaTermianles.size(); i++) {
                        if (listaTermianles.get(i).getCodigo().equals(cliente.getCodigoterminaldefecto().getCodigo())) {
                            terminal = listaTermianles.get(i);
                            break;
                        }
                    }
                    seleccionarTerminal(busqueda);
                    // listaClientes =
                    // clienteServicio.obtenerClientesPorComercializadora(comercializadora.getCodigo());

                    // seleccionarCliente();
                    break;
                case "agco":
                    habilitarComer = false;
                    habilitarCli = true;
                    habilitarTerminal = true;
                    for (int i = 0; i < listaComercializadora.size(); i++) {
                        if (listaComercializadora.get(i).getCodigo()
                                .equals(dataUser.getUser().getCodigocomercializadora())) {
                            comercializadora = listaComercializadora.get(i);
                            break;
                        }
                    }
                    seleccionarComerc(busqueda);
                    for (int i = 0; i < listaTermianles.size(); i++) {
                        if (listaTermianles.get(i).getCodigo().equals(dataUser.getUser().getCodigoterminal())) {
                            terminal = listaTermianles.get(i);
                            break;
                        }
                    }
                    seleccionarTerminal(busqueda);
                    break;
                default:
                    break;
            }
        }
    }

    public void obtenerPrepedidos() throws ParseException {
        try {
            // Preservar en memoria cualquier volumen digitado en filas NUE antes de recargar
            sincronizarBorradoresVolumen();

            // Sincronizar terminal y codTerminal si alguno viene nulo o vacio
            if ((codTerminal == null || codTerminal.trim().isEmpty()) && terminal != null
                    && terminal.getCodigo() != null) {
                codTerminal = terminal.getCodigo();
            }
            if ((terminal == null || terminal.getCodigo() == null) && codTerminal != null
                    && !codTerminal.trim().isEmpty() && listaTermianles != null) {
                for (Terminal t : listaTermianles) {
                    if (t != null && codTerminal.equals(t.getCodigo())) {
                        terminal = t;
                        break;
                    }
                }
            }

            if (fechaInicial == null) {
                fechaInicial = new Date();
            }
            // Sincronizar fechaFinal con fechaInicial si viene nulo (búsqueda por un solo
            // día)
            // En esta pantalla (prepedidosolicitud_1) la búsqueda es por un único día
            fechaFinal = fechaInicial;
            // Esta pantalla siempre busca por fecha de DESPACHO (tipofecha=2)
            tipoFecha = "2";
            DateFormat date = new SimpleDateFormat("yyyy/MM/dd");
            /* fechas para hacer la consulta */
            String fechaI = date.format(fechaInicial);
            String fechaF = date.format(fechaFinal);
            /* fechas para comparar entre las dos y establecer un rango de 7 dias */
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH);
            String dateI = sdf.format(fechaInicial);
            String dateF = sdf.format(fechaFinal);

            Date firstDate = sdf.parse(dateI);
            Date secondDate = sdf.parse(dateF);

            long diff = secondDate.getTime() - firstDate.getTime();
            TimeUnit time = TimeUnit.DAYS;
            long diffrence = time.convert(diff, TimeUnit.MILLISECONDS);
            if (diffrence > 7) {
                this.dialogo(FacesMessage.SEVERITY_ERROR,
                        "LA FECHA DE FIN NO PUEDE SER MAYOR A 7 DÃƒÆ’Ã‚Â AS A LA FECHA DE INICIO");
            } else {
                // String direcc =
                String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                        + "ec.com.infinity.modelo.prepedido/buscarprepedidosgestionintegral?";
                listPrepedido = new ArrayList<>();
                listDetNP = new ArrayList<>();

                Calendar cal = Calendar.getInstance();
                cal.setTime(firstDate);
                while (cal.getTime().compareTo(secondDate) <= 0) {
                    String fechaStr = date.format(cal.getTime());
                    String pClienteStr = (codCliente == null || codCliente.trim().isEmpty()) ? "-1" : codCliente;
                    String pTerminalStr = (codTerminal == null || codTerminal.trim().isEmpty())
                            ? ((terminal != null && terminal.getCodigo() != null) ? terminal.getCodigo() : "")
                            : codTerminal;
                    String baseUrl = direcc + "pcodigocomercializadora=" + codComer
                            + "&pcodigocliente=" + pClienteStr
                            + "&pcodigoterminal=" + pTerminalStr
                            + "&pfechadespacho=" + fechaStr.replace("/", "%2F");

                    url = new URL(baseUrl);

                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setDoInput(true);
                    connection.setRequestMethod("GET");
                    connection.setRequestProperty("Accept", "application/json");
                    connection.setConnectTimeout(30000);
                    connection.setReadTimeout(30000);

                    StringBuilder content = new StringBuilder();
                    try {
                        if (connection.getResponseCode() >= 400) {
                            try (java.io.InputStreamReader isr = new java.io.InputStreamReader(
                                    connection.getErrorStream());
                                    java.io.BufferedReader br = new java.io.BufferedReader(isr)) {
                                String tmp;
                                while ((tmp = br.readLine()) != null) {
                                    content.append(tmp);
                                }
                            }
                            LOG.info("API ERROR Response: " + content.toString());
                        } else {
                            try (java.io.InputStreamReader isr = new java.io.InputStreamReader(
                                    connection.getInputStream());
                                    java.io.BufferedReader br = new java.io.BufferedReader(isr)) {
                                String tmp;
                                while ((tmp = br.readLine()) != null) {
                                    content.append(tmp);
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    String respuesta = content.toString();
                    LOG.info("API Response Integral para fecha " + fechaStr + ": " + respuesta);
                    // esto se añadio para Usar .length() > 0 y .length() == 0 es más seguro y
                    // compatible con las distintas versiones de las librerías JSON en Java.
                    // .isEmpty() y .startsWith("{") se mantienen porque son verificaciones de
                    // formato y null-safety, no de tamaño de array.
                    if (respuesta != null && !respuesta.isEmpty() && respuesta.startsWith("{")) {
                        JSONObject objetoJson = new JSONObject(respuesta);
                        if (objetoJson.has("retorno") && !objetoJson.isNull("retorno")) {
                            JSONArray retorno = objetoJson.getJSONArray("retorno");
                            if (retorno.length() > 0) {
                                for (int indice = 0; indice < retorno.length(); indice++) {
                                    if (!retorno.isNull(indice)) {
                                        JSONObject nt = retorno.getJSONObject(indice);

                                        Prepedido parseNp = new Prepedido();
                                        PrepedidoPK parseNpPK = new PrepedidoPK();
                                        parseNpPK.setNumero(nt.optString("numeroPrepedido", ""));
                                        parseNpPK.setCodigocomercializadora(nt.optString("codigoComercializadora", ""));
                                        parseNpPK.setCodigoabastecedora(codAbas);
                                        parseNp.setPrepedidoPK(parseNpPK);

                                        Comercializadora parseComerc = new Comercializadora();
                                        parseComerc.setCodigo(nt.optString("codigoComercializadora", ""));
                                        parseNp.setComercializadora(parseComerc);

                                        Abastecedora parseAbas = new Abastecedora();
                                        parseAbas.setCodigo(codAbas);
                                        parseNp.setAbastecedora(parseAbas);

                                        String terminalFull = nt.optString("terminal", "");
                                        Terminal parseTerminal = new Terminal();
                                        if (terminalFull.contains("-")) {
                                            parseTerminal
                                                    .setCodigo(terminalFull.substring(0, terminalFull.indexOf("-"))
                                                            .trim());
                                            parseTerminal
                                                    .setNombre(terminalFull.substring(terminalFull.indexOf("-") + 1)
                                                            .trim());
                                        } else {
                                            parseTerminal.setCodigo(terminalFull.trim());
                                        }
                                        parseNp.setCodigoterminal(parseTerminal);

                                        String clienteFull = nt.optString("cliente", "");
                                        Cliente parseCliente = new Cliente();
                                        parseCliente.setClientePK(new ClientePK());
                                        if (clienteFull.contains("-")) {
                                            parseCliente.getClientePK()
                                                    .setCodigo(clienteFull.substring(0, clienteFull.indexOf("-")));
                                            parseCliente.setNombrecomercial(
                                                    clienteFull.substring(clienteFull.indexOf("-") + 1));
                                        } else {
                                            parseCliente.getClientePK().setCodigo(clienteFull);
                                        }
                                        parseNp.setCodigocliente(parseCliente);
                                        parseNp.setCodigoclienteId(parseCliente.getClientePK().getCodigo());

                                        String fVenta = nt.optString("fechaVenta", "").replace("-", "/");
                                        String fDespacho = nt.optString("fechaDespacho", "").replace("-", "/");
                                        parseNp.setFechaventa(fVenta);
                                        parseNp.setFechadespacho(fDespacho);
                                        parseNp.setActiva(nt.optBoolean("activa", true));
                                        parseNp.setCodigoautotanque(nt.optString("codigoAutotanque", "").trim());
                                        parseNp.setCedulaconductor(nt.optString("cedulaConductor", "").trim());
                                        String numFacNt = nt.optString("numeroFacturaSri",
                                                nt.optString("numeroFactura", nt.optString("numerofacturasri", "")))
                                                .trim();
                                        if (!numFacNt.isEmpty() && !"0".equals(numFacNt)
                                                && !"null".equalsIgnoreCase(numFacNt)) {
                                            parseNp.setNumerofacturasri(numFacNt);
                                            parseNp.setFacturada("SI");
                                            String claveNt = parseNpPK.getCodigoabastecedora() + "_"
                                                    + parseNpPK.getCodigocomercializadora() + "_"
                                                    + parseNpPK.getNumero();
                                            mapaFacturasPorPrepedido.put(claveNt, numFacNt);
                                        }
                                        // Usuario que registró el prepedido (necesario para notificaciones push)
                                        String usrPrep = nt.optString("usuarioactual",
                                                nt.optString("usuarioActual", nt.optString("usuario", "")));
                                        parseNp.setUsuarioactual("null".equals(usrPrep) ? "" : usrPrep.trim());

                                        Detalleprepedido dp = new Detalleprepedido();
                                        String prodFull = nt.optString("producto", "");
                                        Producto p = new Producto();
                                        if (prodFull.contains("-")) {
                                            p.setCodigo(prodFull.substring(0, prodFull.indexOf("-")));
                                            p.setNombre(prodFull.substring(prodFull.indexOf("-") + 1));
                                        } else {
                                            p.setCodigo(prodFull);
                                            p.setNombre("");
                                        }
                                        dp.setProducto(p);

                                        try {
                                            dp.setVolumennaturalrequerido(new java.math.BigDecimal(
                                                    nt.optString("volumenNaturalRequerido", "0").trim()));
                                        } catch (Exception e) {
                                            dp.setVolumennaturalrequerido(java.math.BigDecimal.ZERO);
                                        }

                                        try {
                                            dp.setVolumennaturalautorizado(new java.math.BigDecimal(
                                                    nt.optString("volumenNaturalAutorizado", "0").trim()));
                                        } catch (Exception e) {
                                            dp.setVolumennaturalautorizado(java.math.BigDecimal.ZERO);
                                        }

                                        dp.setAutorizado(nt.optString("autorizado", ""));
                                        dp.setActivo(nt.optBoolean("activo", true));
                                        String claveVol = claveDetalleVolumen(parseNpPK, p.getCodigo());
                                        if (!claveVol.isEmpty()) {
                                            if (Boolean.TRUE.equals(dp.getActivo())
                                                    && !"SI".equalsIgnoreCase(dp.getAutorizado())) {
                                                java.math.BigDecimal borrador = mapaVolumenesDigitados.get(claveVol);
                                                if (borrador != null
                                                        && borrador.compareTo(java.math.BigDecimal.ZERO) > 0) {
                                                    dp.setVolumennaturalautorizado(borrador);
                                                }
                                            } else {
                                                mapaVolumenesDigitados.remove(claveVol);
                                            }
                                        }
                                        boolean esNpBanco = parsearBanderaNpBanco(nt);
                                        dp.setNotapedidobco(esNpBanco);

                                        String numNP = nt.optString("numeroNP", "0");
                                        if (numNP == null || numNP.trim().isEmpty() || numNP.equals("null")) {
                                            numNP = "0";
                                        }
                                        dp.setNumeronp(numNP);

                                        PrepedidoSolicitud row = new PrepedidoSolicitud();
                                        row.setPrepedido(parseNp);
                                        java.util.List<Detalleprepedido> singleList = new java.util.ArrayList<>();
                                        singleList.add(dp);
                                        row.setDetalle(singleList);
                                        row.setEstadoForzado(dp.getAutorizado());
                                        row.setNumeroNotaPedidoGenerada(numNP);

                                        listPrepedido.add(row);
                                    }
                                }
                            }
                        }
                    }

                    cal.add(Calendar.DATE, 1);
                }

                if (listPrepedido.isEmpty()) {
                    this.dialogo(FacesMessage.SEVERITY_ERROR,
                            "NO SE ENCONTRARON " + getTituloPantallaPlural().toUpperCase());
                }

                // Agrupar: 1 fila por prepedido con todos sus detalles
                listPrepedido = agruparPorPrepedido(listPrepedido);
                this.listPrepedidoCompleta = new java.util.ArrayList<>(listPrepedido);
                cargarSellosPrepedidos();
                cargarFacturasPrepedidos();
                filtrarAutorizados();
            }
            cargarAsignacionPetroTerminal();
            // habilitarBusqueda();
        } catch (Exception e) {
            e.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error al obtener prepedidos: " + e.getMessage());
        }
    }

    /**
     * Agrupa la lista de PrepedidoSolicitud por número de prepedido (PK completa).
     * Cada grupo resultante tiene UNA fila con todos los Detalleprepedido de ese
     * prepedido.
     */
    private List<PrepedidoSolicitud> agruparPorPrepedido(List<PrepedidoSolicitud> source) {
        java.util.LinkedHashMap<String, PrepedidoSolicitud> mapa = new java.util.LinkedHashMap<>();
        for (PrepedidoSolicitud row : source) {
            PrepedidoPK pk = row.getPrepedido() != null ? row.getPrepedido().getPrepedidoPK() : null;
            String clave = pk != null
                    ? (pk.getCodigoabastecedora() + "_" + pk.getCodigocomercializadora() + "_" + pk.getNumero())
                    : String.valueOf(System.identityHashCode(row));
            if (!mapa.containsKey(clave)) {
                PrepedidoSolicitud agrupado = new PrepedidoSolicitud();
                agrupado.setPrepedido(row.getPrepedido());
                agrupado.setEstadoForzado(null);
                agrupado.setNumeroNotaPedidoGenerada(row.getNumeroNotaPedidoGenerada());
                List<Detalleprepedido> dets = new java.util.ArrayList<>();
                if (row.getDetalle() != null)
                    dets.addAll(row.getDetalle());
                agrupado.setDetalle(dets);
                mapa.put(clave, agrupado);
            } else {
                PrepedidoSolicitud agrupado = mapa.get(clave);
                if (row.getDetalle() != null)
                    agrupado.getDetalle().addAll(row.getDetalle());
                if (!esNumeroNpValido(agrupado.getNumeroNotaPedidoGenerada())
                        && esNumeroNpValido(row.getNumeroNotaPedidoGenerada())) {
                    agrupado.setNumeroNotaPedidoGenerada(row.getNumeroNotaPedidoGenerada());
                }
            }
        }
        return new java.util.ArrayList<>(mapa.values());
    }

    private boolean esNumeroNpValido(String num) {
        if (num == null) {
            return false;
        }
        String t = num.trim();
        return !t.isEmpty() && !"0".equals(t) && !"00".equals(t) && !"null".equalsIgnoreCase(t);
    }

    /**
     * Interpreta el campo notaPedidoBco / notapedidobco del JSON de
     * buscarprepedidosgestionintegral (puede llegar como boolean o String
     * SI/S/true/1).
     */
    private boolean parsearBanderaNpBanco(JSONObject nt) {
        if (nt == null) {
            return false;
        }
        String[] claves = { "notaPedidoBco", "notapedidobco", "notaPedidoBanco" };
        for (String clave : claves) {
            if (nt.has(clave) && !nt.isNull(clave)) {
                Object val = nt.get(clave);
                if (val instanceof Boolean) {
                    return (Boolean) val;
                }
                String s = val.toString().trim();
                if ("true".equalsIgnoreCase(s) || "SI".equalsIgnoreCase(s)
                        || "S".equalsIgnoreCase(s) || "1".equals(s)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String normalizarFechaYmd(String fecha) {
        if (fecha == null) {
            return "";
        }
        String f = fecha.trim();
        if (f.length() >= 10) {
            f = f.substring(0, 10);
        }
        return f.replace('-', '/');
    }

    private void cargarSellosPrepedidos() {
        List<PrepedidoSolicitud> objetivo = (listPrepedidoCompleta != null && !listPrepedidoCompleta.isEmpty())
                ? listPrepedidoCompleta
                : listPrepedido;
        if (objetivo == null || objetivo.isEmpty() || fechaInicial == null) {
            return;
        }
        try {
            SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy/MM/dd");
            // Ampliar ventana de fecha de uso de sellos (fechaInicial - 2 dias hasta
            // max(fechaFinal + 2 dias, hoy))
            Calendar calIni = Calendar.getInstance();
            calIni.setTime(fechaInicial);
            calIni.add(Calendar.DATE, -2);
            Calendar calFin = Calendar.getInstance();
            calFin.setTime(fechaFinal != null ? fechaFinal : fechaInicial);
            calFin.add(Calendar.DATE, 2);
            Date hoy = new Date();
            if (calFin.getTime().before(hoy)) {
                calFin.setTime(hoy);
            }
            String fI = dateFmt.format(calIni.getTime());
            String fF = dateFmt.format(calFin.getTime());

            // Consultar buscarUsoSellos por cada par real (comercializadora, terminal)
            // presente en los prepedidos
            java.util.Set<String> paresComerTerm = new java.util.LinkedHashSet<>();
            String cComerDefecto = (codComer != null && !codComer.trim().isEmpty()) ? codComer.trim() : "0095";
            String cTermDefecto = (codTerminal != null && !codTerminal.trim().isEmpty()) ? codTerminal.trim() : "";
            for (PrepedidoSolicitud sol : objetivo) {
                if (sol == null || sol.getPrepedido() == null) {
                    continue;
                }
                String cCom = (sol.getPrepedido().getPrepedidoPK() != null
                        && sol.getPrepedido().getPrepedidoPK().getCodigocomercializadora() != null
                        && !sol.getPrepedido().getPrepedidoPK().getCodigocomercializadora().trim().isEmpty())
                                ? sol.getPrepedido().getPrepedidoPK().getCodigocomercializadora().trim()
                                : cComerDefecto;
                String cTer = (sol.getPrepedido().getCodigoterminal() != null
                        && sol.getPrepedido().getCodigoterminal().getCodigo() != null
                        && !sol.getPrepedido().getCodigoterminal().getCodigo().trim().isEmpty())
                                ? sol.getPrepedido().getCodigoterminal().getCodigo().trim()
                                : cTermDefecto;
                if (!cTer.isEmpty() && !"-1".equals(cTer)) {
                    paresComerTerm.add(cCom + "|" + cTer);
                }
            }
            if (paresComerTerm.isEmpty()) {
                paresComerTerm.add(cComerDefecto + "|" + (!cTermDefecto.isEmpty() ? cTermDefecto : "-1"));
            }

            List<ec.com.infinityone.modelo.EnvioUsoSello> todosSellos = new ArrayList<>();
            java.util.Map<String, ec.com.infinityone.modelo.EnvioUsoSello> mapSellos = new java.util.HashMap<>();
            for (String par : paresComerTerm) {
                String[] partes = par.split("\\|", -1);
                JSONArray arr = usoSellosServicio.buscarUsoSellos(partes[0], partes[1], fI, fF);
                if (arr == null || arr.length() == 0) {
                    continue;
                }
                for (int i = 0; i < arr.length(); i++) {
                    if (arr.isNull(i)) {
                        continue;
                    }
                    JSONObject obj = arr.getJSONObject(i);
                    ec.com.infinityone.modelo.EnvioUsoSello envio = new ec.com.infinityone.modelo.EnvioUsoSello();
                    envio.setCodigocomercializadora(obj.optString("codigocomercializadora", ""));
                    envio.setCodigoterminal(obj.optString("codigoterminal", ""));
                    envio.setCodigocliente(obj.optString("codigocliente", ""));
                    envio.setPlaca(obj.optString("placa", ""));
                    envio.setFecha(obj.optString("fecha", ""));
                    envio.setNombreconductor(obj.optString("nombreconductor", ""));
                    envio.setNombrecliente(obj.optString("nombrecliente", ""));
                    envio.setNp1(obj.optString("np1", ""));
                    envio.setSelloconcatenado(obj.optString("selloconcatenado", ""));
                    envio.setNpconcatenada(obj.optString("npconcatenada", ""));
                    if (obj.has("codigocomercializadorausasellos") && !obj.isNull("codigocomercializadorausasellos")) {
                        String cUsa = obj.optString("codigocomercializadorausasellos", "").trim();
                        envio.setCodigocomercializadorausasellos("null".equalsIgnoreCase(cUsa) ? "" : cUsa);
                    }
                    if (obj.has("codigoterminalusasellos") && !obj.isNull("codigoterminalusasellos")) {
                        String tUsa = obj.optString("codigoterminalusasellos", "").trim();
                        envio.setCodigoterminalusasellos("null".equalsIgnoreCase(tUsa) ? "" : tUsa);
                    }
                    todosSellos.add(envio);

                    String np1 = envio.getNp1() != null ? envio.getNp1().trim() : "";
                    if (esNumeroNpValido(np1)) {
                        mapSellos.put(np1, envio);
                    }
                    String npConcat = envio.getNpconcatenada() != null ? envio.getNpconcatenada() : "";
                    for (String part : npConcat.split(";")) {
                        String p = part.trim();
                        if (esNumeroNpValido(p)) {
                            mapSellos.put(p, envio);
                        }
                    }
                }
            }

            if (todosSellos.isEmpty()) {
                return;
            }

            // Cruce exacto únicamente por número de Nota de Pedido (tanto NPI como NPB
            // guardan su NP en numeronp al procesar sellos)
            for (PrepedidoSolicitud sol : objetivo) {
                if (sol == null || !sol.isRegistroActivo()) {
                    continue;
                }
                ec.com.infinityone.modelo.EnvioUsoSello match = null;
                if (esNumeroNpValido(sol.getNumeroNotaPedidoGenerada())) {
                    match = mapSellos.get(sol.getNumeroNotaPedidoGenerada().trim());
                }
                if (match == null && sol.getDetalle() != null) {
                    for (Detalleprepedido det : sol.getDetalle()) {
                        if (det != null && esNumeroNpValido(det.getNumeronp())) {
                            match = mapSellos.get(det.getNumeronp().trim());
                            if (match != null) {
                                break;
                            }
                        }
                    }
                }
                if (match != null) {
                    sol.setSellosProcesados(true);
                    sol.setEnvioUsoSello(match);
                }
            }
        } catch (Exception e) {
            LOG.warning("No se pudieron cargar sellos existentes: " + e.getMessage());
        }
    }

    /**
     * Devuelve el volumen natural requerido (solicitado) del producto indicado
     * buscando por nombre en la lista de detalles del PrepedidoSolicitud.
     */
    public java.math.BigDecimal getVolSol(PrepedidoSolicitud ps, String nombreProducto) {
        if (ps == null || ps.getDetalle() == null || nombreProducto == null)
            return java.math.BigDecimal.ZERO;
        for (Detalleprepedido d : ps.getDetalle()) {
            if (d.getProducto() != null && nombreProducto.equalsIgnoreCase(d.getProducto().getNombre())) {
                return d.getVolumennaturalrequerido() != null ? d.getVolumennaturalrequerido()
                        : java.math.BigDecimal.ZERO;
            }
        }
        return java.math.BigDecimal.ZERO;
    }

    /**
     * Devuelve el volumen natural autorizado del producto indicado
     * buscando por nombre en la lista de detalles del PrepedidoSolicitud.
     */
    public java.math.BigDecimal getVolAuto(PrepedidoSolicitud ps, String nombreProducto) {
        if (ps == null || ps.getDetalle() == null || nombreProducto == null)
            return java.math.BigDecimal.ZERO;
        for (Detalleprepedido d : ps.getDetalle()) {
            if (d.getProducto() != null && nombreProducto.equalsIgnoreCase(d.getProducto().getNombre())) {
                return d.getVolumennaturalautorizado() != null ? d.getVolumennaturalautorizado()
                        : java.math.BigDecimal.ZERO;
            }
        }
        return java.math.BigDecimal.ZERO;
    }

    /**
     * Sumatoria de Vol.Sol (requerido) de todas las filas visibles para el producto
     * dado.
     */
    public java.math.BigDecimal getTotalVolSol(String nombreProducto) {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        if (listPrepedido == null)
            return total;
        for (PrepedidoSolicitud ps : listPrepedido) {
            total = total.add(getVolSol(ps, nombreProducto));
        }
        return total;
    }

    /**
     * Sumatoria de Vol.Auto (autorizado) de todas las filas visibles para el
     * producto dado.
     */
    public java.math.BigDecimal getTotalVolAuto(String nombreProducto) {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        if (listPrepedido == null)
            return total;
        for (PrepedidoSolicitud ps : listPrepedido) {
            total = total.add(getVolAuto(ps, nombreProducto));
        }
        return total;
    }

    // ===================== ADMINISTRAR CUPOS =====================

    private static final String[] MESES_ABREV = { "ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep",
            "oct", "nov", "dic" };

    /** Cupo que se está editando en el modal "Administrar cupos". */
    private ec.com.infinityone.modelo.Volumencontrolado cupoEdicion;

    /** Filas (Extra, Súper, Diésel) que muestra la tabla del modal. */
    private List<ec.com.infinityone.modelo.CupoFila> filasCupo = new ArrayList<>();

    private BigDecimal despachoCupoExtra = BigDecimal.ZERO;
    private BigDecimal despachoCupoSuper = BigDecimal.ZERO;
    private BigDecimal despachoCupoDiesel = BigDecimal.ZERO;
    private String codigoComercializadoraCupo;
    private Object fechaCupoServicio;

    /** Extrae yyyy-MM de una fecha String (yyyy/MM/dd o yyyy-MM-dd). */
    private String extraerMes(String fecha) {
        if (fecha != null && fecha.trim().length() >= 7) {
            return fecha.trim().substring(0, 7).replace('/', '-');
        }
        return new SimpleDateFormat("yyyy-MM").format(new Date());
    }

    /** Abre el modal de cupos para el cliente del prepedido seleccionado. */
    public void abrirAdministrarCupos(PrepedidoSolicitud ps) {
        if (ps == null || ps.getPrepedido() == null || ps.getPrepedido().getCodigocliente() == null
                || ps.getPrepedido().getCodigocliente().getClientePK() == null
                || ps.getPrepedido().getPrepedidoPK() == null
                || ps.getPrepedido().getPrepedidoPK().getCodigocomercializadora() == null) {
            this.dialogo(FacesMessage.SEVERITY_WARN, "El prepedido no tiene un cliente asociado");
            return;
        }
        String codCliente = ps.getPrepedido().getCodigocliente().getClientePK().getCodigo();
        String codComercializadora = ps.getPrepedido().getPrepedidoPK().getCodigocomercializadora();
        String nomCliente = ps.getPrepedido().getCodigocliente().getNombrecomercial();
        String mes = extraerMes(ps.getPrepedido().getFechadespacho());

        this.cupoEdicion = new ec.com.infinityone.modelo.Volumencontrolado(codCliente, nomCliente, mes);
        this.filasCupo = new ArrayList<>();
        this.codigoComercializadoraCupo = codComercializadora;
        this.fechaCupoServicio = null;
        this.despachoCupoExtra = BigDecimal.ZERO;
        this.despachoCupoSuper = BigDecimal.ZERO;
        this.despachoCupoDiesel = BigDecimal.ZERO;

        try {
            JSONObject volumen = consultarUltimoVolumenCliente(codComercializadora, codCliente);
            if (volumen != null) {
                JSONObject clave = volumen.optJSONObject("clientevolumenmensualPK");
                if (clave != null) {
                    String codComServicio = clave.optString("codigocomercializadora", "");
                    if (!codComServicio.isEmpty()) {
                        this.codigoComercializadoraCupo = codComServicio;
                    }
                    this.fechaCupoServicio = obtenerFechaClaveVolumen(clave);
                }
                String mesServicio = obtenerMesVolumen(volumen);
                if (mesServicio != null) {
                    this.cupoEdicion.setMes(mesServicio);
                }

                this.cupoEdicion.setAutorizadoext(obtenerVolumen(volumen, "volumenextra"));
                this.cupoEdicion.setAutorizadosup(obtenerVolumen(volumen, "volumensuper"));
                this.cupoEdicion.setAutorizadodie(obtenerVolumen(volumen, "volumendiesel"));

                this.despachoCupoExtra = obtenerVolumen(volumen, "despachovolumenextra");
                this.despachoCupoSuper = obtenerVolumen(volumen, "despachovolumensuper");
                this.despachoCupoDiesel = obtenerVolumen(volumen, "despachovolumendiesel");
                inicializarFilasCupo();
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error al consultar el volumen mensual del cliente " + codCliente, e);
        }

        org.primefaces.PrimeFaces.current().executeScript("PF('dlgAdministrarCupos').show()");
    }

    private JSONObject consultarUltimoVolumenCliente(String codComercializadora, String codCliente)
            throws IOException {
        String endpoint = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                + "ec.com.infinity.modelo.clientevolumenmensual/obtenerultimovolumencliente?pcodigocomercializadora="
                + java.net.URLEncoder.encode(codComercializadora, "UTF-8")
                + "&pcodigocliente=" + java.net.URLEncoder.encode(codCliente, "UTF-8");
        HttpURLConnection connection = null;
        try {
            LOG.info("HTTP GET " + endpoint);
            connection = (HttpURLConnection) new URL(endpoint).openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);

            int httpStatus = connection.getResponseCode();
            InputStream responseStream = httpStatus >= 400 ? connection.getErrorStream() : connection.getInputStream();
            if (responseStream == null) {
                LOG.info("HTTP GET " + endpoint + " -> status=" + httpStatus + ", response=<empty>");
                throw new IOException("El servicio no devolvió contenido (HTTP " + httpStatus + ")");
            }

            StringBuilder contenido = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(responseStream, StandardCharsets.UTF_8))) {
                String linea;
                while ((linea = reader.readLine()) != null) {
                    contenido.append(linea);
                }
            }
            LOG.info("HTTP GET " + endpoint + " -> status=" + httpStatus + ", response=" + contenido);

            JSONObject respuesta = new JSONObject(contenido.toString());
            if (httpStatus < 200 || httpStatus >= 300 || respuesta.optInt("statusCode", httpStatus) != 200) {
                throw new IOException("El servicio de volumen mensual respondió con error: "
                        + respuesta.optString("errorMessage", "HTTP " + httpStatus));
            }

            org.primefaces.shaded.json.JSONArray retorno = respuesta.optJSONArray("retorno");
            return retorno != null && retorno.length() > 0 ? retorno.getJSONObject(0) : null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private BigDecimal obtenerVolumen(JSONObject volumen, String propiedad) {
        Object valor = volumen.opt(propiedad);
        if (valor == null || JSONObject.NULL.equals(valor)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(valor.toString());
    }

    private String obtenerFechaVolumen(JSONObject clave) {
        Object fecha = clave.opt("fecha");
        if (fecha == null || JSONObject.NULL.equals(fecha)) {
            return null;
        }
        String valor = fecha.toString();
        try {
            return new SimpleDateFormat("yyyy-MM-dd").format(new Date(Long.parseLong(valor)));
        } catch (NumberFormatException e) {
            return valor.length() >= 10 ? valor.substring(0, 10) : null;
        }
    }

    private Object obtenerFechaClaveVolumen(JSONObject clave) {
        Object fecha = clave.opt("fecha");
        return fecha == null || JSONObject.NULL.equals(fecha) ? null : fecha;
    }

    private String obtenerMesVolumen(JSONObject volumen) {
        JSONObject clave = volumen.optJSONObject("clientevolumenmensualPK");
        String fecha = clave != null ? obtenerFechaVolumen(clave) : null;
        if (fecha == null) {
            return null;
        }
        return fecha.substring(0, 7);
    }

    private void inicializarFilasCupo() {
        this.filasCupo = new ArrayList<>();
        this.filasCupo.add(new ec.com.infinityone.modelo.CupoFila(cupoEdicion, "EXTRA", "Extra"));
        this.filasCupo.add(new ec.com.infinityone.modelo.CupoFila(cupoEdicion, "SUPER", "Súper"));
        this.filasCupo.add(new ec.com.infinityone.modelo.CupoFila(cupoEdicion, "DIESEL", "Diesel"));
    }

    /** Guarda los cupos editados en el servicio de volumen mensual. */
    public void guardarCupos() {
        if (this.cupoEdicion == null) {
            return;
        }
        if (cupoInvalido(cupoEdicion.getAutorizadoext()) || cupoInvalido(cupoEdicion.getAutorizadosup())
                || cupoInvalido(cupoEdicion.getAutorizadodie())) {
            this.dialogo(FacesMessage.SEVERITY_WARN,
                    "El autorizado debe ser -1 (sin límite) o un valor mayor o igual a 0");
            return;
        }
        if (codigoComercializadoraCupo == null || fechaCupoServicio == null) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se encontró la clave del volumen mensual para guardar");
            return;
        }

        try {
            actualizarVolumenClienteMensual();
            JSONObject volumenActualizado = consultarUltimoVolumenCliente(codigoComercializadoraCupo,
                    cupoEdicion.getCodigocliente());
            if (volumenActualizado == null
                    || obtenerVolumen(volumenActualizado, "volumenextra").compareTo(cupoEdicion.getAutorizadoext()) != 0
                    || obtenerVolumen(volumenActualizado, "volumensuper").compareTo(cupoEdicion.getAutorizadosup()) != 0
                    || obtenerVolumen(volumenActualizado, "volumendiesel")
                            .compareTo(cupoEdicion.getAutorizadodie()) != 0) {
                throw new IOException(
                        "El servicio respondió correctamente, pero el GET posterior devolvió valores distintos");
            }
            this.dialogo(FacesMessage.SEVERITY_INFO, "Cupos guardados correctamente");
            org.primefaces.PrimeFaces.current().executeScript("PF('dlgAdministrarCupos').hide()");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error al guardar el volumen mensual del cliente " + cupoEdicion.getCodigocliente(),
                    e);
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se pudieron guardar los cupos en el servicio");
        }
    }

    private void actualizarVolumenClienteMensual() throws IOException {
        JSONObject clave = new JSONObject();
        clave.put("codigocomercializadora", codigoComercializadoraCupo);
        clave.put("codigocliente", cupoEdicion.getCodigocliente());
        clave.put("fecha", fechaCupoServicio);

        JSONObject payload = new JSONObject();
        payload.put("clientevolumenmensualPK", clave);
        payload.put("volumenextra", cupoEdicion.getAutorizadoext());
        payload.put("volumensuper", cupoEdicion.getAutorizadosup());
        payload.put("volumendiesel", cupoEdicion.getAutorizadodie());
        payload.put("usuarioactual", dataUser != null && dataUser.getUser() != null
                ? dataUser.getUser().getNombrever()
                : JSONObject.NULL);
        payload.put("despachovolumenextra", despachoCupoExtra);
        payload.put("despachovolumensuper", despachoCupoSuper);
        payload.put("despachovolumendiesel", despachoCupoDiesel);

        String endpoint = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                + "ec.com.infinity.modelo.clientevolumenmensual/porId";
        HttpURLConnection connection = null;
        try {
            LOG.info("HTTP PUT request key={comercializadora=" + codigoComercializadoraCupo + ", cliente="
                    + cupoEdicion.getCodigocliente() + ", fecha=" + fechaCupoServicio + "}, authorized={extra="
                    + cupoEdicion.getAutorizadoext() + ", super=" + cupoEdicion.getAutorizadosup() + ", diesel="
                    + cupoEdicion.getAutorizadodie() + "}");
            LOG.info("HTTP PUT " + endpoint);
            connection = (HttpURLConnection) new URL(endpoint).openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("PUT");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);

            try (OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream(),
                    StandardCharsets.UTF_8)) {
                writer.write(payload.toString());
            }

            int httpStatus = connection.getResponseCode();
            InputStream responseStream = httpStatus >= 400 ? connection.getErrorStream() : connection.getInputStream();
            StringBuilder contenido = new StringBuilder();
            if (responseStream != null) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(responseStream, StandardCharsets.UTF_8))) {
                    String linea;
                    while ((linea = reader.readLine()) != null) {
                        contenido.append(linea);
                    }
                }
            }
            LOG.info("HTTP PUT " + endpoint + " -> status=" + httpStatus + ", response="
                    + (contenido.length() > 0 ? contenido : "<empty>"));

            if (httpStatus < 200 || httpStatus >= 300) {
                throw new IOException("HTTP " + httpStatus + ": " + contenido);
            }
            if (contenido.length() > 0) {
                JSONObject respuesta = new JSONObject(contenido.toString());
                if (respuesta.has("statusCode") && respuesta.optInt("statusCode") != 200) {
                    throw new IOException(respuesta.optString("errorMessage", "Error del servicio"));
                }
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private boolean cupoInvalido(BigDecimal v) {
        return v == null || v.compareTo(ec.com.infinityone.modelo.Volumencontrolado.SIN_LIMITE) < 0;
    }

    public void cancelarCupos() {
        this.cupoEdicion = null;
        this.filasCupo = new ArrayList<>();
    }

    public List<ec.com.infinityone.modelo.CupoFila> getFilasCupo() {
        return filasCupo;
    }

    /** Título del modal: "mes de control 2026-oct , Cliente: 12345678-ftapia". */
    public String getTituloCupos() {
        if (cupoEdicion == null) {
            return "";
        }
        String mesTxt = cupoEdicion.getMes();
        try {
            int m = Integer.parseInt(mesTxt.substring(5, 7));
            mesTxt = mesTxt.substring(0, 4) + "-" + MESES_ABREV[m - 1];
        } catch (Exception e) {
            // se deja el mes tal cual
        }
        return "mes de control " + mesTxt + " , Cliente: " + cupoEdicion.getCodigocliente() + "-"
                + (cupoEdicion.getNombrecliente() != null ? cupoEdicion.getNombrecliente() : "");
    }

    /** Despacho mensual devuelto por el servicio de volumen del cliente. */
    public BigDecimal getDespachoCupo(String nombreProducto) {
        if ("EXTRA".equalsIgnoreCase(nombreProducto)) {
            return despachoCupoExtra;
        } else if ("SUPER".equalsIgnoreCase(nombreProducto)) {
            return despachoCupoSuper;
        }
        return despachoCupoDiesel;
    }

    /** Saldo = autorizado - despacho, salvo cuando alguno sea -1. */
    public BigDecimal getSaldoCupo(String nombreProducto) {
        if (cupoEdicion == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal autorizado;
        if ("EXTRA".equalsIgnoreCase(nombreProducto)) {
            autorizado = cupoEdicion.getAutorizadoext();
        } else if ("SUPER".equalsIgnoreCase(nombreProducto)) {
            autorizado = cupoEdicion.getAutorizadosup();
        } else {
            autorizado = cupoEdicion.getAutorizadodie();
        }
        BigDecimal despacho = getDespachoCupo(nombreProducto);
        if ((autorizado != null && autorizado.compareTo(BigDecimal.valueOf(-1)) == 0)
                || (despacho != null && despacho.compareTo(BigDecimal.valueOf(-1)) == 0)) {
            return BigDecimal.valueOf(-1);
        }
        return (autorizado != null ? autorizado : BigDecimal.ZERO)
                .subtract(despacho != null ? despacho : BigDecimal.ZERO);
    }

    public ec.com.infinityone.modelo.Volumencontrolado getCupoEdicion() {
        return cupoEdicion;
    }

    public void setCupoEdicion(ec.com.infinityone.modelo.Volumencontrolado cupoEdicion) {
        this.cupoEdicion = cupoEdicion;
    }

    /**
     * Calcula el saldo de volumen solicitado: Total Asignado - Programa Despachos
     * PyS
     */
    public java.math.BigDecimal getSaldoVolSol(String nombreProducto) {
        java.math.BigDecimal totalAsig = (this.asignacionPetroTerminal != null)
                ? this.asignacionPetroTerminal.getTotalSolPorProducto(nombreProducto)
                : java.math.BigDecimal.ZERO;
        java.math.BigDecimal totalDespacho = getTotalVolSol(nombreProducto);
        return totalAsig.subtract(totalDespacho);
    }

    /**
     * Calcula el saldo de volumen autorizado: Total Asignado - Programa Despachos
     * PyS
     */
    public java.math.BigDecimal getSaldoVolAuto(String nombreProducto) {
        java.math.BigDecimal totalAsig = (this.asignacionPetroTerminal != null)
                ? this.asignacionPetroTerminal.getTotalAutoPorProducto(nombreProducto)
                : java.math.BigDecimal.ZERO;
        java.math.BigDecimal totalDespacho = getTotalVolAuto(nombreProducto);
        return totalAsig.subtract(totalDespacho);
    }

    /**
     * Recalcula la sumatoria de totales de la asignación (Inicial + Adicional
     * acumulado + Adicional nuevo digitado)
     */
    public void recalcularAsignacionTotales() {
        if (this.asignacionPetroTerminal != null) {
            this.asignacionPetroTerminal.calcularTotales();

            BigDecimal deltaExt = this.adicionalNuevoExt != null ? this.adicionalNuevoExt : BigDecimal.ZERO;
            BigDecimal deltaDie = this.adicionalNuevoDie != null ? this.adicionalNuevoDie : BigDecimal.ZERO;
            BigDecimal deltaSup = this.adicionalNuevoSup != null ? this.adicionalNuevoSup : BigDecimal.ZERO;

            if (this.asignacionPetroTerminal.getEppasigtotalautorizadoext() != null) {
                this.asignacionPetroTerminal.setEppasigtotalautorizadoext(
                        this.asignacionPetroTerminal.getEppasigtotalautorizadoext().add(deltaExt));
            }
            if (this.asignacionPetroTerminal.getEppasigtotalautorizadodie() != null) {
                this.asignacionPetroTerminal.setEppasigtotalautorizadodie(
                        this.asignacionPetroTerminal.getEppasigtotalautorizadodie().add(deltaDie));
            }
            if (this.asignacionPetroTerminal.getEppasigtotalautorizadosup() != null) {
                this.asignacionPetroTerminal.setEppasigtotalautorizadosup(
                        this.asignacionPetroTerminal.getEppasigtotalautorizadosup().add(deltaSup));
            }
        }
    }

    public void cargarAsignacionPetroTerminal() {
        this.adicionalNuevoExt = BigDecimal.ZERO;
        this.adicionalNuevoDie = BigDecimal.ZERO;
        this.adicionalNuevoSup = BigDecimal.ZERO;
        try {
            String codComerc = (this.comercializadora != null && this.comercializadora.getCodigo() != null)
                    ? this.comercializadora.getCodigo()
                    : null;
            String codTerm = (this.terminal != null) ? this.terminal.getCodigo() : null;
            Date fechaD = this.fechaInicial; // Fecha de despacho

            if (codComerc != null && codTerm != null && fechaD != null) {
                Asignacionpetroterminal asig = asignacionPetroTerminalServicio.obtenerAsignacion(codComerc, codTerm,
                        fechaD);
                if (asig != null) {
                    this.asignacionPetroTerminal = asig;
                } else {
                    this.asignacionPetroTerminal = new Asignacionpetroterminal(
                            new AsignacionpetroterminalPK(codComerc, codTerm, fechaD));
                    this.asignacionPetroTerminal.setTerminal(this.terminal);
                }
            } else {
                if (this.asignacionPetroTerminal == null) {
                    this.asignacionPetroTerminal = new Asignacionpetroterminal();
                }
            }
            this.asignacionPetroTerminal.calcularTotales();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error al cargar asignacion de petro terminal", e);
            if (this.asignacionPetroTerminal == null) {
                this.asignacionPetroTerminal = new Asignacionpetroterminal();
            }
        }
    }

    /**
     * Actualiza o registra la asignación de Petro Terminal llamando al servicio
     * REST gestionarasignacion, sumando el valor adicional digitado al acumulado
     */
    public void actualizarAsignacionPetroTerminal() {
        try {
            if (this.comercializadora == null || this.comercializadora.getCodigo() == null) {
                this.dialogo(FacesMessage.SEVERITY_WARN, "Debe seleccionar una comercializadora");
                return;
            }
            if (this.terminal == null || this.terminal.getCodigo() == null) {
                this.dialogo(FacesMessage.SEVERITY_WARN, "Debe seleccionar un terminal");
                return;
            }
            if (this.fechaInicial == null) {
                this.dialogo(FacesMessage.SEVERITY_WARN, "Debe seleccionar una fecha de despacho");
                return;
            }

            if (this.asignacionPetroTerminal == null) {
                this.asignacionPetroTerminal = new Asignacionpetroterminal();
            }

            AsignacionpetroterminalPK pk = this.asignacionPetroTerminal.getAsignacionpetroterminalPK();
            if (pk == null) {
                pk = new AsignacionpetroterminalPK();
                this.asignacionPetroTerminal.setAsignacionpetroterminalPK(pk);
            }
            pk.setCodigocomercializadora(this.comercializadora.getCodigo());
            pk.setCodigoterminal(this.terminal.getCodigo());
            pk.setFecha(this.fechaInicial);

            this.asignacionPetroTerminal.setTerminal(this.terminal);
            String user = (this.dataUser != null && this.dataUser.getUserConected() != null)
                    ? this.dataUser.getUserConected()
                    : "FT";
            this.asignacionPetroTerminal.setUsuarioactual(user);

            // Consultar el registro guardado actualmente en el servidor para obtener el
            // acumulado base real
            Asignacionpetroterminal asigGuardada = null;
            try {
                asigGuardada = asignacionPetroTerminalServicio.obtenerAsignacion(
                        this.comercializadora.getCodigo(),
                        this.terminal.getCodigo(),
                        this.fechaInicial);
            } catch (Exception ex) {
                LOG.log(Level.WARNING, "No se pudo obtener asignacion guardada del servidor, usando instancia local",
                        ex);
            }

            BigDecimal baseExt = (asigGuardada != null && asigGuardada.getEppasigadicionalautorizadoext() != null)
                    ? asigGuardada.getEppasigadicionalautorizadoext()
                    : (this.asignacionPetroTerminal.getEppasigadicionalautorizadoext() != null
                            ? this.asignacionPetroTerminal.getEppasigadicionalautorizadoext()
                            : BigDecimal.ZERO);

            BigDecimal baseDie = (asigGuardada != null && asigGuardada.getEppasigadicionalautorizadodie() != null)
                    ? asigGuardada.getEppasigadicionalautorizadodie()
                    : (this.asignacionPetroTerminal.getEppasigadicionalautorizadodie() != null
                            ? this.asignacionPetroTerminal.getEppasigadicionalautorizadodie()
                            : BigDecimal.ZERO);

            BigDecimal baseSup = (asigGuardada != null && asigGuardada.getEppasigadicionalautorizadosup() != null)
                    ? asigGuardada.getEppasigadicionalautorizadosup()
                    : (this.asignacionPetroTerminal.getEppasigadicionalautorizadosup() != null
                            ? this.asignacionPetroTerminal.getEppasigadicionalautorizadosup()
                            : BigDecimal.ZERO);

            BigDecimal deltaExt = this.adicionalNuevoExt != null ? this.adicionalNuevoExt : BigDecimal.ZERO;
            BigDecimal deltaDie = this.adicionalNuevoDie != null ? this.adicionalNuevoDie : BigDecimal.ZERO;
            BigDecimal deltaSup = this.adicionalNuevoSup != null ? this.adicionalNuevoSup : BigDecimal.ZERO;

            // Se suma el nuevo adicional al acumulado previo
            this.asignacionPetroTerminal.setEppasigadicionalautorizadoext(baseExt.add(deltaExt));
            this.asignacionPetroTerminal.setEppasigadicionalautorizadodie(baseDie.add(deltaDie));
            this.asignacionPetroTerminal.setEppasigadicionalautorizadosup(baseSup.add(deltaSup));

            // Recalcula los totales (Inicial + Adicional acumulado)
            this.asignacionPetroTerminal.calcularTotales();

            int codigo = asignacionPetroTerminalServicio.gestionarAsignacion(this.asignacionPetroTerminal);
            if (codigo == 200) {
                cargarAsignacionPetroTerminal();
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error al actualizar asignacion de petro terminal", e);
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error al actualizar asignación: " + e.getMessage());
        }
    }

    public BigDecimal getAdicionalNuevoExt() {
        return adicionalNuevoExt;
    }

    public void setAdicionalNuevoExt(BigDecimal adicionalNuevoExt) {
        this.adicionalNuevoExt = adicionalNuevoExt;
    }

    public BigDecimal getAdicionalNuevoDie() {
        return adicionalNuevoDie;
    }

    public void setAdicionalNuevoDie(BigDecimal adicionalNuevoDie) {
        this.adicionalNuevoDie = adicionalNuevoDie;
    }

    public BigDecimal getAdicionalNuevoSup() {
        return adicionalNuevoSup;
    }

    public void setAdicionalNuevoSup(BigDecimal adicionalNuevoSup) {
        this.adicionalNuevoSup = adicionalNuevoSup;
    }

    public Asignacionpetroterminal getAsignacionPetroTerminal() {
        if (this.asignacionPetroTerminal == null) {
            this.asignacionPetroTerminal = new Asignacionpetroterminal();
        }
        return asignacionPetroTerminal;
    }

    public void setAsignacionPetroTerminal(Asignacionpetroterminal asignacionPetroTerminal) {
        this.asignacionPetroTerminal = asignacionPetroTerminal;
    }

    public void save() throws ParseException {
        DateFormat date = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat fechFormat = new SimpleDateFormat("yyyy-MM-dd'T'11:00:00'Z'");
        Calendar c = Calendar.getInstance();
        c.setTime(fechaVenta);
        // c.add(Calendar.D, 0);
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH);
        String dateV = sdf.format(fechaVenta);
        String dateD = sdf.format(fechaDespacho);

        // SimpleDateFormat fechaS = new SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH);
        // SimpleDateFormat fechP = new SimpleDateFormat("yyyy-MM-dd'T'11:00:00'Z'");
        // String dateP = fechaS.format(new Date());
        // fechP.parse(dateP);
        Date firstDate = sdf.parse(dateV);
        Date secondDate = sdf.parse(dateD);

        long diff = secondDate.getTime() - firstDate.getTime();
        TimeUnit time = TimeUnit.DAYS;
        long diffrence = time.convert(diff, TimeUnit.MILLISECONDS);

        System.out.println("The difference in days is : " + diffrence);
        if (comercializadora.getActivo().equals("S")) {
            if (diffrence > 7) {
                this.dialogo(FacesMessage.SEVERITY_ERROR,
                        "LA FECHA DE DESPACHO NO PUEDE SER MAYOR A 7 DÍAS A LA FECHA DE VENTA");
            } else {
                npPK.setNumero(null);
                np.setPrepedidoPK(npPK);
                np.setCodigoterminal(terminal);
                np.setActiva(true);
                np.setFacturada("NO");
                np.setCodigoclienteId(cliente.getClientePK().getCodigo());
                np.setFechaventa(fechFormat.format(fechaVenta));
                np.setFechadespacho(fechFormat.format(fechaDespacho));
                np.setCodigoautotanque("");
                np.setCedulaconductor("");
                np.setNumerofacturasri("0");
                np.setRespuestageneracionoeepp("");
                np.setAdelantar(false);
                np.setRespuestaanulacionoeepp("");
                np.setTramaenviadagoe("");
                np.setTramarecibidagoe("");
                np.setTramarenviadaaoe("");
                np.setTramarecibidaaoe("");
                np.setUsuarioactual(dataUser.getUser().getNombrever());
                if (prefijo == null || prefijo.trim().isEmpty()) {
                    prefijo = resolverPrefijoComercializadora(codComer);
                }
                np.setPrefijo(prefijo);
                np.setObservacion("Bco: " + nomBanco + " - Cta: " + numCuenta + " - Ch: " + numCheque);

                // Armar lista de detalles para los 3 productos fijos
                List<Detalleprepedido> listaDetalles = new ArrayList<>();
                String usuario = dataUser.getUser().getNombrever();
                Medida medidaFija = new Medida();
                medidaFija.setCodigo("01");

                // Fila 1 - EXTRA 9901
                if (detNP1.getVolumennaturalrequerido() == null) {
                    detNP1.setVolumennaturalrequerido(BigDecimal.ZERO);
                }
                // Validación: forzar a ZERO si el valor es negativo
                if (detNP1.getVolumennaturalrequerido().compareTo(BigDecimal.ZERO) < 0) {
                    detNP1.setVolumennaturalrequerido(BigDecimal.ZERO);
                }
                Producto prod1 = new Producto();
                prod1.setCodigo("9901");
                prod1.setNombre("EXTRA");
                DetalleprepedidoPK pk1 = new DetalleprepedidoPK();
                pk1.setNumero(null);
                pk1.setCodigoabastecedora(codAbas);
                pk1.setCodigocomercializadora(codComer);
                pk1.setCodigoproducto("9901");
                pk1.setCodigomedida("01");
                detNP1.setDetalleprepedidoPK(pk1);
                detNP1.setProducto(prod1);
                detNP1.setMedida(medidaFija);
                detNP1.setVolumennaturalautorizado(BigDecimal.ZERO);
                detNP1.setUsuarioactual(usuario);
                detNP1.setCompartimento1(BigDecimal.ZERO);
                detNP1.setCompartimento2(BigDecimal.ZERO);
                detNP1.setCompartimento3(BigDecimal.ZERO);
                detNP1.setCompartimento4(BigDecimal.ZERO);
                detNP1.setCompartimento5(BigDecimal.ZERO);
                detNP1.setCompartimento6(BigDecimal.ZERO);
                detNP1.setCompartimento7(BigDecimal.ZERO);
                detNP1.setCompartimento8(BigDecimal.ZERO);
                detNP1.setCompartimento9(BigDecimal.ZERO);
                detNP1.setCompartimento10(BigDecimal.ZERO);
                detNP1.setSelloinicial(0);
                detNP1.setSellofinal(0);
                // Solo incluir EXTRA si el volumen ingresado es mayor a cero
                if (detNP1.getVolumennaturalrequerido().compareTo(BigDecimal.ZERO) > 0) {
                    listaDetalles.add(detNP1);
                }

                // Fila 2 - SUPER 9903
                if (detNP2.getVolumennaturalrequerido() == null) {
                    detNP2.setVolumennaturalrequerido(BigDecimal.ZERO);
                }
                // Validación: forzar a ZERO si el valor es negativo
                if (detNP2.getVolumennaturalrequerido().compareTo(BigDecimal.ZERO) < 0) {
                    detNP2.setVolumennaturalrequerido(BigDecimal.ZERO);
                }
                Producto prod2 = new Producto();
                prod2.setCodigo("9903");
                prod2.setNombre("SUPER");
                DetalleprepedidoPK pk2 = new DetalleprepedidoPK();
                pk2.setNumero(null);
                pk2.setCodigoabastecedora(codAbas);
                pk2.setCodigocomercializadora(codComer);
                pk2.setCodigoproducto("9903");
                pk2.setCodigomedida("01");
                detNP2.setDetalleprepedidoPK(pk2);
                detNP2.setProducto(prod2);
                detNP2.setMedida(medidaFija);
                detNP2.setVolumennaturalautorizado(BigDecimal.ZERO);
                detNP2.setUsuarioactual(usuario);
                detNP2.setCompartimento1(BigDecimal.ZERO);
                detNP2.setCompartimento2(BigDecimal.ZERO);
                detNP2.setCompartimento3(BigDecimal.ZERO);
                detNP2.setCompartimento4(BigDecimal.ZERO);
                detNP2.setCompartimento5(BigDecimal.ZERO);
                detNP2.setCompartimento6(BigDecimal.ZERO);
                detNP2.setCompartimento7(BigDecimal.ZERO);
                detNP2.setCompartimento8(BigDecimal.ZERO);
                detNP2.setCompartimento9(BigDecimal.ZERO);
                detNP2.setCompartimento10(BigDecimal.ZERO);
                detNP2.setSelloinicial(0);
                detNP2.setSellofinal(0);
                // Solo incluir SUPER si el volumen ingresado es mayor a cero
                if (detNP2.getVolumennaturalrequerido().compareTo(BigDecimal.ZERO) > 0) {
                    listaDetalles.add(detNP2);
                }

                // Fila 3 - DIESEL 9904
                if (detNP3.getVolumennaturalrequerido() == null) {
                    detNP3.setVolumennaturalrequerido(BigDecimal.ZERO);
                }
                // Validación: forzar a ZERO si el valor es negativo
                if (detNP3.getVolumennaturalrequerido().compareTo(BigDecimal.ZERO) < 0) {
                    detNP3.setVolumennaturalrequerido(BigDecimal.ZERO);
                }
                Producto prod3 = new Producto();
                prod3.setCodigo("9904");
                prod3.setNombre("DIESEL");
                DetalleprepedidoPK pk3 = new DetalleprepedidoPK();
                pk3.setNumero(null);
                pk3.setCodigoabastecedora(codAbas);
                pk3.setCodigocomercializadora(codComer);
                pk3.setCodigoproducto("9904");
                pk3.setCodigomedida("01");
                detNP3.setDetalleprepedidoPK(pk3);
                detNP3.setProducto(prod3);
                detNP3.setMedida(medidaFija);
                detNP3.setVolumennaturalautorizado(BigDecimal.ZERO);
                detNP3.setUsuarioactual(usuario);
                detNP3.setCompartimento1(BigDecimal.ZERO);
                detNP3.setCompartimento2(BigDecimal.ZERO);
                detNP3.setCompartimento3(BigDecimal.ZERO);
                detNP3.setCompartimento4(BigDecimal.ZERO);
                detNP3.setCompartimento5(BigDecimal.ZERO);
                detNP3.setCompartimento6(BigDecimal.ZERO);
                detNP3.setCompartimento7(BigDecimal.ZERO);
                detNP3.setCompartimento8(BigDecimal.ZERO);
                detNP3.setCompartimento9(BigDecimal.ZERO);
                detNP3.setCompartimento10(BigDecimal.ZERO);
                detNP3.setSelloinicial(0);
                detNP3.setSellofinal(0);
                // Solo incluir DIESEL si el volumen ingresado es mayor a cero
                if (detNP3.getVolumennaturalrequerido().compareTo(BigDecimal.ZERO) > 0) {
                    listaDetalles.add(detNP3);
                }

                // Validación: debe haber al menos un producto con volumen > 0
                if (listaDetalles.isEmpty()) {
                    this.dialogo(FacesMessage.SEVERITY_ERROR,
                            "Debe ingresar volumen mayor a cero en al menos un producto.");
                    return;
                }

                envNP.setPrepedido(np);
                envNP.setDetalle(listaDetalles);
                if (editarPrepedido) {
                    // editItems(envNP);
                } else {
                    addItems(envNP);
                }
            }
        } else {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "LA COMERCIALIZADORA SE ENCUENTRA INACTIVA");
        }
    }

    public void addItems(PrepedidoSolicitud envNP) {
        try {
            String respuesta = "";
            // String trama = "";
            // String direcc =
            // "https://www.supertech.ec:8443/infinityone1/resources/ec.com.infinity.modelo.prepedido";
            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                    + "ec.com.infinity.modelo.prepedido";
            url = new URL(direcc);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "PostmanRuntime/7.28.4");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);

            OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream());
            ObjectMapper mapper = new ObjectMapper();
            String jsonStr = mapper.writeValueAsString(envNP);

            System.out.println("FT:: addItems OBJETO PREPEDIDO " + jsonStr);

            try (DataOutputStream out = new DataOutputStream(connection.getOutputStream())) {
                out.write(jsonStr.getBytes("UTF-8"));
                out.flush();
            }

            StringBuilder contentBuilder = new StringBuilder();
            if (connection.getResponseCode() >= 400) {
                InputStream errorStream = connection.getErrorStream();
                if (errorStream != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(errorStream, "UTF-8"))) {
                        String tmp;
                        while ((tmp = br.readLine()) != null) {
                            contentBuilder.append(tmp);
                        }
                    }
                }
                String errStr = contentBuilder.toString();
                System.out.println("FT:: ERROR HTTP " + connection.getResponseCode() + " BODY: " + errStr);
                this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR HTTP " + connection.getResponseCode() + ": " + errStr);
                return;
            } else {
                try (InputStreamReader isr = new InputStreamReader(connection.getInputStream(), "UTF-8");
                        BufferedReader br = new BufferedReader(isr)) {
                    String tmp;
                    while ((tmp = br.readLine()) != null) {
                        contentBuilder.append(tmp);
                    }
                }
            }
            respuesta = contentBuilder.toString();
            JSONObject objetoJson = new JSONObject(respuesta);
            String devMsg = objetoJson.optString("developerMessage", "");
            String[] parts = devMsg.split(";");
            if (parts.length > 0) {
                numeroNotaPedio = parts[0];
            }
            if (parts.length > 1) {
                tramaGrabada = parts[1];
            }

            if (connection.getResponseCode() == 200 || connection.getResponseCode() == 201) {
                envNP.getPrepedido().getPrepedidoPK().setNumero(numeroNotaPedio);
                this.dialogo(FacesMessage.SEVERITY_INFO, "PREPEDIDO REGISTRADO EXITOSAMENTE");
                // Regresar a la pantalla inicial con cliente en -1 (todos los clientes)
                filtrosGuardados = false;
                mostarPantallaInicial = true;
                mostarPrepedido = false;
                this.cliente = null;
                this.codCliente = "";
                if (fechaDespacho != null) {
                    fechaInicial = fechaDespacho;
                }
                if (this.terminal != null && this.terminal.getCodigo() != null) {
                    this.codTerminal = this.terminal.getCodigo();
                }
                // Sincronizar clientes y estado para la pantalla principal (modo busqueda 1)
                seleccionarTerminal(1);
                obtenerPrepedidos();
            } else {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR AL REGISTRAR PREPEDIDO");
                System.out.println("FT:: ERROR EN addItems RESPONSECODE " + connection.getResponseCode());
                System.out.println("FT:: ERROR EN addItems RESPONSEMESSAGE " + connection.getResponseMessage());
            }

        } catch (Exception e) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR AL REGISTRAR PREPEDIDO: " + e);
            e.printStackTrace();
        }
    }

    public void editarPrepedido(Prepedido prepedidoAuxiliar) {
        try {
            String respuesta = "";
            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim() + "ec.com.infinity.modelo.prepedido/porId";
            url = new URL(direcc);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("PUT");
            connection.setRequestProperty("Content-type", "application/json");

            OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream());
            ObjectMapper mapper = new ObjectMapper();
            String jsonStr = mapper.writeValueAsString(prepedidoAuxiliar);
            DataOutputStream out = new DataOutputStream(connection.getOutputStream());
            out.write(jsonStr.getBytes());
            out.flush();
            out.close();

            if (connection.getResponseCode() == 200) {
                // this.dialogo(FacesMessage.SEVERITY_INFO, "TRAMA INGRESADA EXITOSAMENTE");
            } else {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR AL INGRESAR TRAMA");
                System.out.println(connection.getResponseCode());
                System.out.println(connection.getResponseMessage());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void dialogoAnulacionPrepedido(PrepedidoSolicitud envNP) {
        sincronizarBorradoresVolumen();
        boolean esNpb = "NPB".equals(obtenerCodigoEstado(envNP));
        if (esPrepedidoAutorizado(envNP) && !esNpb) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se puede anular un prepedido que ya está autorizado.");
            return;
        }
        this.envNP = envNP;
        this.prepedidoAuxiliar = envNP.getPrepedido();
        if (!envNP.isRegistroActivo() || !this.prepedidoAuxiliar.isActiva()) {
            this.dialogo(FacesMessage.SEVERITY_ERROR,
                    "NO SE PUEDE ANULAR ESTA NOTA DE PEDIDO, PORQUE YA SE ENCUENTRA ANULADA");
        } /*
           * else if (this.prepedidoAuxiliar.getFacturada() != null &&
           * "SI".equalsIgnoreCase(this.prepedidoAuxiliar.getFacturada().trim())) {
           * this.dialogo(FacesMessage.SEVERITY_ERROR,
           * "NO SE PUEDE ANULAR ESTA NOTA DE PEDIDO, PORQUE SE ENCUENTRA FACTURADA");
           * }
           */ else {
            PrimeFaces.current().executeScript("PF('deleteProductDialog').show()");
        }
    }

    // ===================== VALIDACION CUPO MENSUAL AL AUTORIZAR
    // =====================

    /** Mensaje unificado (una linea por producto) para el dialogo de cupo. */
    private String mensajeValidacionCupo;

    public String getMensajeValidacionCupo() {
        return mensajeValidacionCupo;
    }

    /** Muestra el dialogo con los errores de cupo (bloquea la autorizacion). */
    private void mostrarErrorCupo(String mensajeHtml) {
        this.mensajeValidacionCupo = mensajeHtml;
        PrimeFaces.current().ajax().update("formValCupo");
        PrimeFaces.current().executeScript("PF('dlgValidacionCupo').show();");
    }

    private BigDecimal sumarVolumenAutorizadoProducto(PrepedidoSolicitud ps, String codigoProducto) {
        BigDecimal total = BigDecimal.ZERO;
        if (ps.getDetalle() != null) {
            for (ec.com.infinityone.modelo.Detalleprepedido det : ps.getDetalle()) {
                if (det.getProducto() != null && codigoProducto.equals(det.getProducto().getCodigo())
                        && det.getVolumennaturalautorizado() != null) {
                    total = total.add(det.getVolumennaturalautorizado());
                }
            }
        }
        return total;
    }

    private BigDecimal leerDecimalJson(JSONObject o, String clave) {
        if (o == null || o.isNull(clave)) {
            return null;
        }
        return new BigDecimal(o.get(clave).toString());
    }

    /**
     * Consulta controlvolumencliente y valida por producto que el cupo mensual
     * (volumenX) cubra el despacho (despachovolumenX). Cupo -1 = sin limite.
     *
     * @return null si es valido; mensaje HTML (una linea por error) si no.
     */
    private String validarCupoMensual(PrepedidoSolicitud ps) {
        try {
            PrepedidoPK pk = ps.getPrepedido().getPrepedidoPK();
            String codCliente = ps.getPrepedido().getCodigocliente().getClientePK().getCodigo();
            String mes = extraerMes(ps.getPrepedido().getFechadespacho()); // yyyy-MM
            int anio = Integer.parseInt(mes.substring(0, 4));
            int mesNum = Integer.parseInt(mes.substring(5, 7));

            BigDecimal vExtra = sumarVolumenAutorizadoProducto(ps, "9901");
            BigDecimal vSuper = sumarVolumenAutorizadoProducto(ps, "9903");
            BigDecimal vDiesel = sumarVolumenAutorizadoProducto(ps, "9904");

            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                    + "ec.com.infinity.modelo.clientevolumenmensual/controlvolumencliente?"
                    + "pcodigocomercializadora="
                    + java.net.URLEncoder.encode(pk.getCodigocomercializadora().trim(), "UTF-8")
                    + "&pcodigocliente=" + java.net.URLEncoder.encode(codCliente.trim(), "UTF-8")
                    + "&panio=" + anio
                    + "&pmes=" + mesNum
                    + "&pvolumenextra=" + vExtra.toPlainString()
                    + "&pvolumensuper=" + vSuper.toPlainString()
                    + "&pvolumendiesel=" + vDiesel.toPlainString();
            HttpURLConnection connection = (HttpURLConnection) new URL(direcc).openConnection();
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);
            if (connection.getResponseCode() != 200) {
                LOG.warning("controlvolumencliente HTTP " + connection.getResponseCode());
                return "No se pudo validar el cupo mensual del cliente (HTTP " + connection.getResponseCode() + ").";
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                String tmp;
                while ((tmp = br.readLine()) != null) {
                    sb.append(tmp);
                }
            }
            JSONObject resp = new JSONObject(sb.toString());
            if (!resp.isNull("statusCode") && resp.getInt("statusCode") != 200) {
                return "No se pudo validar el cupo mensual del cliente: "
                        + (resp.isNull("errorMessage") ? "error en el servicio" : resp.getString("errorMessage"));
            }
            JSONArray retorno = resp.isNull("retorno") ? null : resp.getJSONArray("retorno");
            if (retorno == null || retorno.length() == 0 || retorno.isNull(0)) {
                return "No se pudo validar el cupo mensual del cliente: el servicio no devolvio informacion.";
            }
            JSONObject r = retorno.getJSONObject(0);

            StringBuilder errores = new StringBuilder();
            agregarErrorCupo(errores, "Extra", vExtra, leerDecimalJson(r, "volumenextra"),
                    leerDecimalJson(r, "despachovolumenextra"));
            agregarErrorCupo(errores, "Súper", vSuper, leerDecimalJson(r, "volumensuper"),
                    leerDecimalJson(r, "despachovolumensuper"));
            agregarErrorCupo(errores, "Diesel", vDiesel, leerDecimalJson(r, "volumendiesel"),
                    leerDecimalJson(r, "despachovolumendiesel"));
            return errores.length() == 0 ? null : errores.toString();
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error al validar cupo mensual: " + e.getMessage(), e);
            return "No se pudo validar el cupo mensual del cliente: " + e.getMessage();
        }
    }

    private void agregarErrorCupo(StringBuilder errores, String producto, BigDecimal solicitado, BigDecimal cupo,
            BigDecimal despacho) {
        if (solicitado.compareTo(BigDecimal.ZERO) <= 0 || cupo == null || despacho == null) {
            return; // producto sin volumen a autorizar o sin control definido
        }
        boolean ok = cupo.compareTo(new BigDecimal("-1")) == 0 || cupo.compareTo(despacho) >= 0;
        if (!ok) {
            if (errores.length() > 0) {
                errores.append("<br/>");
            }
            errores.append("Volumen de ").append(producto)
                    .append(" solicitado excede el límite aprobado por la Arch!. DEBE MODIFICARLO");
        }
    }

    /**
     * Paso previo del boton Autorizar de la fila: valida cupo mensual y solo si
     * es correcto abre la confirmacion.
     */
    public void validarAutorizacionDirecta(PrepedidoSolicitud ps) {
        sincronizarBorradoresVolumen();
        if (ps == null || ps.getDetalle() == null) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No hay prepedido seleccionado o detalles vacíos.");
            return;
        }
        boolean hayVolumen = false;
        for (ec.com.infinityone.modelo.Detalleprepedido det : ps.getDetalle()) {
            if (det.getVolumennaturalautorizado() != null
                    && det.getVolumennaturalautorizado().compareTo(BigDecimal.ZERO) > 0) {
                hayVolumen = true;
                break;
            }
        }
        if (!hayVolumen) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Debe ingresar al menos un volumen mayor a cero para autorizar.");
            return;
        }
        String error = validarCupoMensual(ps);
        if (error != null) {
            mostrarErrorCupo(error);
            return;
        }
        this.envNP = ps;
        PrimeFaces.current().executeScript("PF('autorizarDirectoDialog').show();");
    }

    public void dialogoAutorizacionPrepedido(PrepedidoSolicitud envNP) {
        if (!envNP.getPrepedido().isActiva()) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se puede autorizar porque el prepedido está anulado.");
            return;
        }

        // Validar que al menos un producto de este prepedido tenga vol.auto > 0
        boolean hayVolumenAutorizado = false;
        if (envNP.getDetalle() != null) {
            for (ec.com.infinityone.modelo.Detalleprepedido det : envNP.getDetalle()) {
                if (det.getVolumennaturalautorizado() != null
                        && det.getVolumennaturalautorizado().compareTo(java.math.BigDecimal.ZERO) > 0) {
                    hayVolumenAutorizado = true;
                    break;
                }
            }
        }

        if (!hayVolumenAutorizado) {
            this.dialogo(FacesMessage.SEVERITY_ERROR,
                    "Debe ingresar un volumen autorizado mayor a 0 en al menos un producto antes de autorizar.");
            return;
        }

        String errorCupo = validarCupoMensual(envNP);
        if (errorCupo != null) {
            mostrarErrorCupo(errorCupo);
            return;
        }

        this.envNP = envNP;

        PrimeFaces.current().ajax().update("formAutorizar");
        PrimeFaces.current().executeScript("PF('autorizarGenerarDialog').show();");
    }

    public void autorizarPrepedido() {
        if (this.envNP != null) {
            for (PrepedidoSolicitud p : listPrepedido) {
                p.setAutorizar(false);
            }
            this.envNP.setAutorizar(true);
            this.detalleAAutorizar = null; // bulk auth
            procesarAutorizacion();
            PrimeFaces.current().executeScript("PF('autorizarDialog').hide()");
        }
    }

    public void cancelar() {
        restaurarFiltrosBusqueda();
        mostarPantallaInicial = true;
        mostarPrepedido = false;
        if (this.terminal != null && this.terminal.getCodigo() != null) {
            this.codTerminal = this.terminal.getCodigo();
        }
        // Sincronizar clientes y estado para la pantalla principal (modo busqueda 1)
        seleccionarTerminal(1);
        try {
            if (codComer != null && !codComer.trim().isEmpty()
                    && codTerminal != null && !codTerminal.trim().isEmpty()) {
                obtenerPrepedidos();
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error al refrescar prepedidos al cancelar: " + e.getMessage(), e);
        }
    }

    public void cancelarAutorizacion() {
        if (this.envNP != null) {
            this.envNP.setAutorizar(false);
            PrimeFaces.current().executeScript("PF('autorizarDialog').hide()");
        }
    }

    /**
     * Autoriza un prepedido específico (fila individual) desde el diálogo
     * autorizarGenerarDialog.
     * Marca únicamente la fila seleccionada como autorizar=true y llama al
     * procesamiento.
     */
    public void autorizarProductoDetalle(ec.com.infinityone.modelo.Detalleprepedido det) {
        if (this.envNP == null) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No hay prepedido seleccionado.");
            return;
        }

        // Limpiar cualquier marcador previo
        if (listPrepedido != null) {
            for (PrepedidoSolicitud p : listPrepedido) {
                p.setAutorizar(false);
            }
        }

        // Marcar el prepedido actual como a autorizar
        this.envNP.setAutorizar(true);
        this.detalleAAutorizar = det;

        // procesarAutorizacion enviará solo el detalleAAutorizar si no es nulo
        procesarAutorizacion();
    }

    public void autorizarPrepedidoDirecto(PrepedidoSolicitud envNP) {
        if (envNP == null || envNP.getDetalle() == null) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No hay prepedido seleccionado o detalles vacíos.");
            return;
        }

        boolean hasGreaterThanZero = false;
        for (ec.com.infinityone.modelo.Detalleprepedido det : envNP.getDetalle()) {
            if (det.getVolumennaturalautorizado() != null
                    && det.getVolumennaturalautorizado().compareTo(BigDecimal.ZERO) > 0) {
                hasGreaterThanZero = true;
                break;
            }
        }

        if (!hasGreaterThanZero) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Debe ingresar al menos un volumen mayor a cero para autorizar.");
            return;
        }

        // Limpiar cualquier marcador previo
        if (listPrepedido != null) {
            for (PrepedidoSolicitud p : listPrepedido) {
                p.setAutorizar(false);
            }
        }

        this.envNP = envNP;
        this.envNP.setAutorizar(true);
        this.detalleAAutorizar = null; // null significa autorizar todos los detalles de este prepedido

        procesarAutorizacion();
    }

    public static class FilaGenerarNota {
        private PrepedidoSolicitud prepedidoSolicitud;
        private ec.com.infinityone.modelo.Detalleprepedido detalle;
        private String codigoProductoClienteSeleccionado;
        private java.util.List<Producto> listaProductosFiltrada;
        private String numeroNotaPedidoGenerada;

        public FilaGenerarNota(PrepedidoSolicitud ps, ec.com.infinityone.modelo.Detalleprepedido det) {
            this.prepedidoSolicitud = ps;
            this.detalle = det;
            this.listaProductosFiltrada = new java.util.ArrayList<>();
            if (det != null && det.getNumeronp() != null
                    && !det.getNumeronp().trim().isEmpty()
                    && !det.getNumeronp().equals("0")) {
                this.numeroNotaPedidoGenerada = det.getNumeronp();
            } else {
                this.numeroNotaPedidoGenerada = "00";
            }
        }

        public ec.com.infinityone.modelo.Detalleprepedido getDetalle() {
            return detalle;
        }

        public void setDetalle(ec.com.infinityone.modelo.Detalleprepedido detalle) {
            this.detalle = detalle;
        }

        public String getNumeroNotaPedidoGenerada() {
            return numeroNotaPedidoGenerada;
        }

        public void setNumeroNotaPedidoGenerada(String numeroNotaPedidoGenerada) {
            this.numeroNotaPedidoGenerada = numeroNotaPedidoGenerada;
        }

        public java.util.List<Producto> getListaProductosFiltrada() {
            return listaProductosFiltrada;
        }

        public void setListaProductosFiltrada(java.util.List<Producto> listaProductosFiltrada) {
            this.listaProductosFiltrada = listaProductosFiltrada;
        }

        public PrepedidoSolicitud getPrepedidoSolicitud() {
            return prepedidoSolicitud;
        }

        public void setPrepedidoSolicitud(PrepedidoSolicitud ps) {
            this.prepedidoSolicitud = ps;
        }

        public String getCodigoProductoClienteSeleccionado() {
            return codigoProductoClienteSeleccionado;
        }

        public void setCodigoProductoClienteSeleccionado(String codigo) {
            this.codigoProductoClienteSeleccionado = codigo;
        }

        public boolean isBloqueado() {
            if (numeroNotaPedidoGenerada != null && !"00".equals(numeroNotaPedidoGenerada)
                    && !"0".equals(numeroNotaPedidoGenerada)) {
                return true;
            }
            if (detalle == null) {
                return true;
            }
            java.math.BigDecimal volAutorizado = detalle.getVolumennaturalautorizado();
            return volAutorizado == null || volAutorizado.compareTo(java.math.BigDecimal.ZERO) <= 0;
        }

        public boolean isGenerado() {
            return numeroNotaPedidoGenerada != null && !"00".equals(numeroNotaPedidoGenerada)
                    && !"0".equals(numeroNotaPedidoGenerada) && !numeroNotaPedidoGenerada.trim().isEmpty();
        }
    }

    private java.util.List<FilaGenerarNota> listaDetallesGenerar;
    private java.util.List<Producto> listaProductosClienteModal;

    public java.util.List<FilaGenerarNota> getListaDetallesGenerar() {
        return listaDetallesGenerar;
    }

    public void setListaDetallesGenerar(java.util.List<FilaGenerarNota> listaDetallesGenerar) {
        this.listaDetallesGenerar = listaDetallesGenerar;
    }

    public java.util.List<Producto> getListaProductosClienteModal() {
        return listaProductosClienteModal;
    }

    public void setListaProductosClienteModal(java.util.List<Producto> listaProductosClienteModal) {
        this.listaProductosClienteModal = listaProductosClienteModal;
    }

    private String filtroAutorizado = "";
    private java.util.List<PrepedidoSolicitud> listPrepedidoCompleta;

    public String getFiltroAutorizado() {
        return filtroAutorizado;
    }

    public void setFiltroAutorizado(String filtroAutorizado) {
        this.filtroAutorizado = filtroAutorizado;
    }

    public java.util.List<PrepedidoSolicitud> getListPrepedidoCompleta() {
        return listPrepedidoCompleta;
    }

    public void setListPrepedidoCompleta(java.util.List<PrepedidoSolicitud> listPrepedidoCompleta) {
        this.listPrepedidoCompleta = listPrepedidoCompleta;
    }

    private final java.util.Map<String, java.math.BigDecimal> mapaVolumenesDigitados = new java.util.HashMap<>();

    private String claveDetalleVolumen(PrepedidoPK pk, String codProducto) {
        if (pk == null || pk.getNumero() == null || codProducto == null || codProducto.trim().isEmpty()) {
            return "";
        }
        String abas = pk.getCodigoabastecedora() != null ? pk.getCodigoabastecedora().trim() : "";
        String com = pk.getCodigocomercializadora() != null ? pk.getCodigocomercializadora().trim() : "";
        return abas + "_" + com + "_" + pk.getNumero().trim() + "_" + codProducto.trim();
    }

    public void registrarVolumenDigitado(PrepedidoSolicitud ps, Detalleprepedido det) {
        if (ps == null || ps.getPrepedido() == null || det == null || det.getProducto() == null) {
            return;
        }
        String clave = claveDetalleVolumen(ps.getPrepedido().getPrepedidoPK(), det.getProducto().getCodigo());
        if (clave.isEmpty()) {
            return;
        }
        if ("SI".equalsIgnoreCase(det.getAutorizado()) || !ps.isRegistroActivo()) {
            mapaVolumenesDigitados.remove(clave);
            return;
        }
        java.math.BigDecimal vol = det.getVolumennaturalautorizado();
        if (vol != null && vol.compareTo(java.math.BigDecimal.ZERO) > 0) {
            mapaVolumenesDigitados.put(clave, vol);
        } else {
            mapaVolumenesDigitados.remove(clave);
        }
    }

    public void sincronizarBorradoresVolumen() {
        List<PrepedidoSolicitud> fuente = (listPrepedidoCompleta != null && !listPrepedidoCompleta.isEmpty())
                ? listPrepedidoCompleta
                : listPrepedido;
        if (fuente == null) {
            return;
        }
        for (PrepedidoSolicitud ps : fuente) {
            if (ps == null || ps.getPrepedido() == null || ps.getDetalle() == null) {
                continue;
            }
            for (Detalleprepedido det : ps.getDetalle()) {
                registrarVolumenDigitado(ps, det);
            }
        }
    }

    private void limpiarBorradoresPrepedido(PrepedidoSolicitud ps) {
        if (ps == null || ps.getPrepedido() == null || ps.getDetalle() == null) {
            return;
        }
        for (Detalleprepedido det : ps.getDetalle()) {
            if (det != null && det.getProducto() != null) {
                String clave = claveDetalleVolumen(ps.getPrepedido().getPrepedidoPK(), det.getProducto().getCodigo());
                if (!clave.isEmpty()) {
                    mapaVolumenesDigitados.remove(clave);
                }
            }
        }
    }

    public boolean esPrepedidoAutorizado(PrepedidoSolicitud ps) {
        if (ps == null) {
            return false;
        }
        if ("SI".equalsIgnoreCase(ps.getEstadoForzado())) {
            return true;
        }
        if (ps.getDetalle() != null) {
            for (Detalleprepedido d : ps.getDetalle()) {
                if (d != null && "SI".equalsIgnoreCase(d.getAutorizado())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void filtrarAutorizados() {
        sincronizarBorradoresVolumen();
        if (listPrepedidoCompleta == null)
            return;
        if (filtroAutorizado == null || filtroAutorizado.trim().isEmpty()) {
            this.listPrepedido = new java.util.ArrayList<>(listPrepedidoCompleta);
        } else if ("SI".equalsIgnoreCase(filtroAutorizado)) {
            this.listPrepedido = listPrepedidoCompleta.stream()
                    .filter(this::esPrepedidoAutorizado)
                    .collect(java.util.stream.Collectors.toList());
        } else if ("NO".equalsIgnoreCase(filtroAutorizado)) {
            this.listPrepedido = listPrepedidoCompleta.stream()
                    .filter(p -> !esPrepedidoAutorizado(p))
                    .collect(java.util.stream.Collectors.toList());
        } else {
            this.listPrepedido = listPrepedidoCompleta.stream()
                    .filter(p -> filtroAutorizado.equalsIgnoreCase(obtenerCodigoEstado(p)))
                    .collect(java.util.stream.Collectors.toList());
        }
    }

    /**
     * Retorna el código de 3 letras del estado actual del prepedido según la
     * jerarquía:
     * - ANU: Anulada (inactiva)
     * - SEL: Sellos entregados (sellos procesados)
     * - FAC: Facturada Infinity (factura SRI/Infinity generada)
     * - NPB: Generada NP-Banco
     * - NPI: Generada NP-Infinity
     * - AUT: Autorizada (activa y autorizada)
     * - NUE: Nueva (activa y no autorizada)
     */
    public String obtenerCodigoEstado(PrepedidoSolicitud ps) {
        if (ps == null) {
            return "---";
        }
        if (!ps.isRegistroActivo()) {
            return "ANU";
        }
        if (ps.isSellosProcesados()) {
            return "SEL";
        }
        if (tieneFacturaGenerada(ps)) {
            return "FAC";
        }
        if (ps.isGeneradaNpBanco()) {
            return "NPB";
        }
        if (ps.isGeneradaNpInfinity()) {
            return "NPI";
        }
        if (esPrepedidoAutorizado(ps) || ps.isTodosProductosAutorizados()) {
            return "AUT";
        }
        return "NUE";
    }

    /**
     * Retorna la descripción larga legible del estado para el tooltip (title).
     */
    public String obtenerDescripcionEstado(PrepedidoSolicitud ps) {
        if (ps == null) {
            return "";
        }
        String cod = obtenerCodigoEstado(ps);
        switch (cod) {
            case "ANU":
                return "ANULADA";
            case "SEL":
                return "SELLOS ENTREGADOS";
            case "FAC":
                return "FACTURADA INFINITY";
            case "NPB":
                return "GENERADA NP-BANCO";
            case "NPI":
                return "GENERADA NP-INFITNY";
            case "AUT":
                return "AUTORIZADA (ACTIVA Y AUTORIZADA)";
            case "NUE":
                return "NUEVA (ACTIVA Y NO AUTORIZADA)";
            default:
                return "---";
        }
    }

    /**
     * Retorna la clase CSS correspondiente al badge del estado.
     */
    public String obtenerClaseEstado(PrepedidoSolicitud ps) {
        if (ps == null) {
            return "badge-nue";
        }
        String cod = obtenerCodigoEstado(ps);
        switch (cod) {
            case "ANU":
                return "badge-anu";
            case "SEL":
                return "badge-sel";
            case "FAC":
                return "badge-fac";
            case "NPB":
                return "badge-npb";
            case "NPI":
                return "badge-npi";
            case "AUT":
                return "badge-aut";
            case "NUE":
            default:
                return "badge-nue";
        }
    }

    public void generarNotaPedido(PrepedidoSolicitud envNP) {
        if (!esPrepedidoAutorizado(envNP)) {
            this.dialogo(FacesMessage.SEVERITY_ERROR,
                    "El prepedido debe estar autorizado para generar la nota de pedido.");
            return;
        }

        // Control de cliente ANTES de abrir la pantalla de generación de NP
        if (!clientePuedeGenerarNP(envNP)) {
            this.dialogo(FacesMessage.SEVERITY_FATAL,
                    "Este cliente NO está autorizado para generar NP. Consulte con el administrador para verificar su condición");
            return;
        }

        this.envNP = envNP;

        // Cargar productos del cliente
        if (listaBancos == null || listaBancos.isEmpty()) {
            obtenerBanco();
        }
        try {
            if (envNP.getPrepedido() != null && envNP.getPrepedido().getCodigocliente() != null) {
                String codCliente = envNP.getPrepedido().getCodigocliente().getClientePK().getCodigo();
                String codComer = envNP.getPrepedido().getPrepedidoPK().getCodigocomercializadora();
                listaProductosClienteModal = cliProdServicio.obtenerProductos(codComer, codCliente);
            } else {
                listaProductosClienteModal = new java.util.ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            listaProductosClienteModal = new java.util.ArrayList<>();
        }

        // Cargar todos los detalles del mismo prepedido para el modal
        listaDetallesGenerar = new java.util.ArrayList<>();
        if (envNP != null && envNP.getPrepedido() != null && envNP.getDetalle() != null) {
            for (ec.com.infinityone.modelo.Detalleprepedido det : envNP.getDetalle()) {
                if (det == null || det.getProducto() == null) {
                    continue;
                }

                FilaGenerarNota fila = new FilaGenerarNota(envNP, det);

                java.util.List<Producto> filtrada = new java.util.ArrayList<>();
                String prodRef = det.getProducto().getCodigo();
                for (Producto p : listaProductosClienteModal) {
                    if (prodRef != null && prodRef.equals(p.getProductogenerico())) {
                        filtrada.add(p);
                    }
                }
                fila.setListaProductosFiltrada(filtrada);
                if (!filtrada.isEmpty()) {
                    fila.setCodigoProductoClienteSeleccionado(filtrada.get(0).getCodigo());
                }

                listaDetallesGenerar.add(fila);
            }
        }

        org.primefaces.PrimeFaces.current().ajax().update("formGenerar");
        String titulo = escaparJs("Generar Nota Pedido Infinity " + construirTituloGenerar(envNP));
        org.primefaces.PrimeFaces.current().executeScript(
                "try{var d=PF('generarDialog');"
                        + "var t=d.titlebar?d.titlebar.find('.ui-dialog-title'):d.jq.find('.ui-dialog-title');"
                        + "t.text('" + titulo + "');}catch(e){}"
                        + "PF('generarDialog').show();");
    }

    /**
     * Control PyS: si la comercializadora es 0002 y el cliente tiene forma de pago
     * 03,
     * su contrato no debe estar vencido. Si faltan datos, se permite (igual que
     * NotapedidoBean1).
     */
    private boolean clientePuedeGenerarNP(PrepedidoSolicitud sol) {
        if (sol == null || sol.getPrepedido() == null) {
            return true;
        }
        String comer = sol.getPrepedido().getPrepedidoPK() != null
                ? sol.getPrepedido().getPrepedidoPK().getCodigocomercializadora()
                : codComer;
        Cliente cli = resolverClienteCompleto(sol.getPrepedido().getCodigocliente(), comer);
        if (cli != null) {
            sol.getPrepedido().setCodigocliente(cli);
        }
        if (cli == null || cli.getFehavencimientocontrato() == null) {
            return true;
        }

        java.time.LocalDate hoy = java.time.LocalDate.now();
        java.time.LocalDate fechaVencimiento = new java.util.Date(cli.getFehavencimientocontrato().getTime())
                .toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();

        if ("0002".equalsIgnoreCase(comer)
                && cli.getCodigoformapago() != null
                && "03".equalsIgnoreCase(cli.getCodigoformapago().getCodigo())) {
            return !fechaVencimiento.isBefore(hoy);
        }
        return true;
    }

    /**
     * Devuelve el cliente con datos actualizados en tiempo real desde la BD
     * (porComercializadoraCliente).
     * Si falla la llamada o no se encuentra, busca en listaClientes o retorna el
     * del prepedido como fallback.
     */
    private Cliente resolverClienteCompleto(Cliente cliPrep) {
        return resolverClienteCompleto(cliPrep, null);
    }

    private Cliente resolverClienteCompleto(Cliente cliPrep, String comer) {
        if (cliPrep == null) {
            return null;
        }
        String codCli = cliPrep.getClientePK() != null ? cliPrep.getClientePK().getCodigo() : null;
        String codComercializadora = (comer != null && !comer.trim().isEmpty()) ? comer : codComer;
        if (cliPrep.getClientePK() != null && cliPrep.getClientePK().getCodigocomercializadora() != null
                && !cliPrep.getClientePK().getCodigocomercializadora().trim().isEmpty()) {
            codComercializadora = cliPrep.getClientePK().getCodigocomercializadora();
        }

        if (codCli != null && !codCli.trim().isEmpty() && codComercializadora != null
                && !codComercializadora.trim().isEmpty()) {
            try {
                List<Cliente> listFresh = clienteServicio.obtenerClientesPorID(codComercializadora, codCli);
                if (listFresh != null && !listFresh.isEmpty() && listFresh.get(0) != null) {
                    Cliente cliFresh = listFresh.get(0);
                    // Sincronizar en listaClientes si existe en memoria
                    if (listaClientes != null) {
                        for (int i = 0; i < listaClientes.size(); i++) {
                            Cliente c = listaClientes.get(i);
                            if (c != null && c.getClientePK() != null && codCli.equals(c.getClientePK().getCodigo())) {
                                listaClientes.set(i, cliFresh);
                                break;
                            }
                        }
                    }
                    return cliFresh;
                }
            } catch (Exception e) {
                LOG.log(Level.WARNING,
                        "Error al consultar cliente en tiempo real para validacion de NP: " + e.getMessage(), e);
            }
        }

        // Fallback a los datos en memoria si la consulta fresca no responde
        if (cliPrep.getCodigoformapago() != null && cliPrep.getFehavencimientocontrato() != null) {
            return cliPrep;
        }
        if (codCli != null && listaClientes != null) {
            for (Cliente c : listaClientes) {
                if (c != null && c.getClientePK() != null && codCli.equals(c.getClientePK().getCodigo())) {
                    return c;
                }
            }
        }
        return cliPrep;
    }

    private String construirTituloGenerar(PrepedidoSolicitud sol) {
        try {
            if (sol == null || sol.getPrepedido() == null) {
                return "";
            }
            Prepedido p = sol.getPrepedido();
            StringBuilder sb = new StringBuilder();
            if (p.getPrepedidoPK() != null) {
                sb.append("| Sol: ").append(p.getPrepedidoPK().getNumero());
            }
            if (p.getCodigocliente() != null) {
                sb.append(" | Cliente: ");
                if (p.getCodigocliente().getClientePK() != null) {
                    sb.append(p.getCodigocliente().getClientePK().getCodigo()).append(" - ");
                }
                String nombre = p.getCodigocliente().getNombrecomercial();
                sb.append(nombre != null ? nombre : "");
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    // =====================================================================
    // GENERAR FACTURA INFINITY (misma lógica que facturacionDirectaBean)
    // =====================================================================

    public static class FilaGenerarFactura {
        private PrepedidoSolicitud prepedidoSolicitud;
        private ec.com.infinityone.modelo.Detalleprepedido detalle;
        private String numeroNotaPedido;
        private String numeroFactura = "0";

        public FilaGenerarFactura(PrepedidoSolicitud ps, ec.com.infinityone.modelo.Detalleprepedido det) {
            this.prepedidoSolicitud = ps;
            this.detalle = det;
            boolean tieneVolumen = det != null && det.getVolumennaturalautorizado() != null
                    && det.getVolumennaturalautorizado().compareTo(java.math.BigDecimal.ZERO) > 0;
            if (tieneVolumen && det.getNumeronp() != null && !det.getNumeronp().trim().isEmpty()
                    && !det.getNumeronp().trim().equals("0") && !det.getNumeronp().trim().equals("00")) {
                this.numeroNotaPedido = det.getNumeronp().trim();
            } else {
                this.numeroNotaPedido = "00";
            }
        }

        public PrepedidoSolicitud getPrepedidoSolicitud() {
            return prepedidoSolicitud;
        }

        public ec.com.infinityone.modelo.Detalleprepedido getDetalle() {
            return detalle;
        }

        public String getNumeroNotaPedido() {
            return numeroNotaPedido;
        }

        public String getNumeroFactura() {
            return numeroFactura;
        }

        public void setNumeroFactura(String numeroFactura) {
            this.numeroFactura = numeroFactura;
        }

        public boolean isTieneNotaPedido() {
            return numeroNotaPedido != null && !"00".equals(numeroNotaPedido);
        }

        public boolean isGenerado() {
            return numeroFactura != null && !numeroFactura.trim().isEmpty() && !"0".equals(numeroFactura.trim());
        }

        public boolean isTieneVolumenAutorizado() {
            return detalle != null && detalle.getVolumennaturalautorizado() != null
                    && detalle.getVolumennaturalautorizado().compareTo(java.math.BigDecimal.ZERO) > 0;
        }

        public boolean isBloqueado() {
            return !isTieneNotaPedido() || !isTieneVolumenAutorizado() || isGenerado();
        }
    }

    private java.util.List<FilaGenerarFactura> listaDetallesFactura;
    private java.util.Map<String, String> mapaFacturasPorPrepedido = new java.util.HashMap<>();

    public java.util.Map<String, String> getMapaFacturasPorPrepedido() {
        return mapaFacturasPorPrepedido;
    }

    public void setMapaFacturasPorPrepedido(java.util.Map<String, String> mapaFacturasPorPrepedido) {
        this.mapaFacturasPorPrepedido = mapaFacturasPorPrepedido;
    }

    public String clavePrepedido(PrepedidoSolicitud ps) {
        if (ps == null || ps.getPrepedido() == null || ps.getPrepedido().getPrepedidoPK() == null) {
            return "";
        }
        PrepedidoPK pk = ps.getPrepedido().getPrepedidoPK();
        return pk.getCodigoabastecedora() + "_" + pk.getCodigocomercializadora() + "_" + pk.getNumero();
    }

    public boolean tieneFacturaGenerada(PrepedidoSolicitud ps) {
        if (ps == null || ps.getPrepedido() == null || ps.getPrepedido().getPrepedidoPK() == null) {
            return false;
        }
        String clave = clavePrepedido(ps);
        if (mapaFacturasPorPrepedido.containsKey(clave)) {
            String num = mapaFacturasPorPrepedido.get(clave);
            return num != null && !num.trim().isEmpty() && !"0".equals(num.trim());
        }
        String numSri = ps.getPrepedido().getNumerofacturasri();
        if (numSri != null && !numSri.trim().isEmpty() && !"0".equals(numSri.trim())
                && !"null".equalsIgnoreCase(numSri)) {
            mapaFacturasPorPrepedido.put(clave, numSri.trim());
            return true;
        }
        return false;
    }

    public String obtenerNumeroFacturaPrepedido(PrepedidoSolicitud ps) {
        if (ps == null) {
            return null;
        }
        String clave = clavePrepedido(ps);
        if (mapaFacturasPorPrepedido.containsKey(clave)) {
            return mapaFacturasPorPrepedido.get(clave);
        }
        if (ps.getPrepedido() != null && ps.getPrepedido().getNumerofacturasri() != null) {
            String n = ps.getPrepedido().getNumerofacturasri().trim();
            if (!n.isEmpty() && !"0".equals(n) && !"null".equalsIgnoreCase(n)) {
                return n;
            }
        }
        return null;
    }

    private void cargarFacturasPrepedidos() {
        List<PrepedidoSolicitud> objetivo = (listPrepedidoCompleta != null && !listPrepedidoCompleta.isEmpty())
                ? listPrepedidoCompleta
                : listPrepedido;
        if (objetivo == null || objetivo.isEmpty()) {
            return;
        }
        for (PrepedidoSolicitud ps : objetivo) {
            if (ps != null && ps.isGeneradaNpInfinity() && !tieneFacturaGenerada(ps)) {
                if (ps.getDetalle() != null) {
                    for (Detalleprepedido det : ps.getDetalle()) {
                        if (det != null && det.getNumeronp() != null && !det.getNumeronp().trim().isEmpty()
                                && !"0".equals(det.getNumeronp().trim()) && !"00".equals(det.getNumeronp().trim())) {
                            String numFac = consultarNumeroFacturaNP(ps, det.getNumeronp().trim());
                            if (numFac != null && !numFac.trim().isEmpty() && !"0".equals(numFac.trim())) {
                                String clave = clavePrepedido(ps);
                                mapaFacturasPorPrepedido.put(clave, numFac.trim());
                                if (ps.getPrepedido() != null) {
                                    ps.getPrepedido().setNumerofacturasri(numFac.trim());
                                    ps.getPrepedido().setFacturada("SI");
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    public java.util.List<FilaGenerarFactura> getListaDetallesFactura() {
        return listaDetallesFactura;
    }

    public void setListaDetallesFactura(java.util.List<FilaGenerarFactura> listaDetallesFactura) {
        this.listaDetallesFactura = listaDetallesFactura;
    }

    /**
     * Abre el modal "Generar Factura Infinity". Cada fila toma su número de
     * factura real desde la Nota de Pedido (notapedido/porId), de modo que al
     * recargar la pantalla no vuelve a 0.
     */
    public void generarFacturaInfinity(PrepedidoSolicitud ps) {
        if (ps == null || ps.getPrepedido() == null) {
            return;
        }
        if (!ps.isGeneradaNpInfinity()) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Primero debe generar la nota de pedido.");
            return;
        }
        try {
            if (ps.getPrepedido().getCodigocliente() != null
                    && ps.getPrepedido().getCodigocliente().getClientePK() != null) {
                listaProductosClienteModal = cliProdServicio.obtenerProductos(
                        ps.getPrepedido().getPrepedidoPK().getCodigocomercializadora(),
                        ps.getPrepedido().getCodigocliente().getClientePK().getCodigo());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        listaDetallesFactura = new java.util.ArrayList<>();
        if (ps.getDetalle() != null) {
            for (ec.com.infinityone.modelo.Detalleprepedido det : ps.getDetalle()) {
                if (det == null || det.getProducto() == null) {
                    continue;
                }
                FilaGenerarFactura fila = new FilaGenerarFactura(ps, det);
                if (fila.isTieneNotaPedido()) {
                    String numFac = consultarNumeroFacturaNP(ps, fila.getNumeroNotaPedido());
                    fila.setNumeroFactura(numFac);
                    if (fila.isGenerado()) {
                        mapaFacturasPorPrepedido.put(clavePrepedido(ps), numFac.trim());
                        if (ps.getPrepedido() != null) {
                            ps.getPrepedido().setNumerofacturasri(numFac.trim());
                            ps.getPrepedido().setFacturada("SI");
                        }
                    }
                }
                listaDetallesFactura.add(fila);
            }
        }

        org.primefaces.PrimeFaces.current().ajax().update("formFacturar");
        String titulo = escaparJs("Generar Factura Infinity " + construirTituloGenerar(ps));
        org.primefaces.PrimeFaces.current().executeScript(
                "try{var d=PF('generarFacturaDialog');"
                        + "var t=d.titlebar?d.titlebar.find('.ui-dialog-title'):d.jq.find('.ui-dialog-title');"
                        + "t.text('" + titulo + "');}catch(e){}"
                        + "PF('generarFacturaDialog').show();");
    }

    /**
     * Devuelve el número de factura de la NP si ya está facturada; "0" en caso
     * contrario (las NP directas pueden traer numerofacturasri sin estar
     * facturadas, por eso se exige facturada = SI).
     */
    private String consultarNumeroFacturaNP(PrepedidoSolicitud ps, String numeroNP) {
        try {
            PrepedidoPK pk = ps.getPrepedido().getPrepedidoPK();
            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim() + "ec.com.infinity.modelo.notapedido/porId?";
            URL u = new URL(direcc + "codigoabastecedora=" + pk.getCodigoabastecedora()
                    + "&codigocomercializadora=" + pk.getCodigocomercializadora()
                    + "&numero=" + numeroNP);
            HttpURLConnection connection = (HttpURLConnection) u.openConnection();
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);
            if (connection.getResponseCode() != 200) {
                return "0";
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                String tmp;
                while ((tmp = br.readLine()) != null) {
                    sb.append(tmp);
                }
            }
            JSONArray retorno = new JSONObject(sb.toString()).getJSONArray("retorno");
            for (int i = 0; i < retorno.length(); i++) {
                if (!retorno.isNull(i)) {
                    JSONObject np = retorno.getJSONObject(i);
                    String facturada = np.isNull("facturada") ? "" : np.optString("facturada", "").trim();
                    String numFac = np.isNull("numerofacturasri") ? "" : np.optString("numerofacturasri", "").trim();
                    if ("SI".equalsIgnoreCase(facturada) && !numFac.isEmpty() && !"0".equals(numFac)
                            && !"null".equalsIgnoreCase(numFac)) {
                        return numFac;
                    }
                }
            }
        } catch (Exception e) {
            LOG.warning("No se pudo consultar la factura de la NP " + numeroNP + ": " + e.getMessage());
        }
        return "0";
    }

    private int controlDespachoFactura(String codClienteNP) {
        try {
            URL u = new URL(Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                    + "ec.com.infinity.modelo.factura/controlDespacho?pcodigocliente=" + codClienteNP);
            HttpURLConnection connection = (HttpURLConnection) u.openConnection();
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String tmp;
                while ((tmp = br.readLine()) != null) {
                    sb.append(tmp);
                }
            }
            JSONArray retorno = new JSONObject(sb.toString()).getJSONArray("retorno");
            int value = 0;
            for (int i = 0; i < retorno.length(); i++) {
                if (!retorno.isNull(i)) {
                    value = retorno.getInt(i);
                }
            }
            return value;
        } catch (Exception e) {
            e.printStackTrace();
            return -2;
        }
    }

    /** Productos sin factura electrónica (Fichero.PRODUCTOSINFE) => numero "-1". */
    private boolean esProductoSinFe(FilaGenerarFactura fila) {
        String cfg = Fichero.getPRODUCTOSINFE();
        if (cfg == null || fila.getDetalle() == null || fila.getDetalle().getProducto() == null) {
            return false;
        }
        String generico = fila.getDetalle().getProducto().getCodigo();
        for (String s : cfg.split(",")) {
            String cod = s.trim();
            if (cod.isEmpty()) {
                continue;
            }
            if (cod.equals(generico)) {
                return true;
            }
            if (listaProductosClienteModal != null) {
                for (Producto p : listaProductosClienteModal) {
                    if (p != null && generico != null && generico.equals(p.getProductogenerico())
                            && cod.equals(p.getCodigo())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Botón Generar del modal: equivale a save() + generarFacturaParametros() de
     * facturacionDirectaBean.
     */
    public void procesarGenerarFacturaFila(FilaGenerarFactura fila) {
        if (fila == null || fila.getPrepedidoSolicitud() == null || !fila.isTieneNotaPedido()) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "La fila no tiene una nota de pedido generada.");
            return;
        }
        if (fila.isGenerado()) {
            this.dialogo(FacesMessage.SEVERITY_WARN, "Esta nota de pedido ya está facturada.");
            return;
        }
        PrepedidoSolicitud ps = fila.getPrepedidoSolicitud();
        PrepedidoPK pk = ps.getPrepedido().getPrepedidoPK();

        if (comercializadora != null && comercializadora.getActivo() != null
                && !"S".equals(comercializadora.getActivo())) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "LA COMERCIALIZADORA SE ENCUENTRA INACTIVA");
            return;
        }

        // La NP pudo facturarse desde otra pantalla
        String yaFacturada = consultarNumeroFacturaNP(ps, fila.getNumeroNotaPedido());
        if (!"0".equals(yaFacturada)) {
            fila.setNumeroFactura(yaFacturada);
            this.dialogo(FacesMessage.SEVERITY_ERROR,
                    "Usted no puede facturar esa Nota Pedido, porque ya está Facturada");
            return;
        }

        // Control de despacho del cliente
        Cliente cli = resolverClienteCompleto(ps.getPrepedido().getCodigocliente());
        if (cli != null && cli.getClientePK() != null && cli.getControldespacho() > -1) {
            int value = controlDespachoFactura(cli.getClientePK().getCodigo());
            if (cli.getControldespacho() < value) {
                this.dialogo(FacesMessage.SEVERITY_ERROR,
                        "Este cliente tiene mas facturas sin despachar que las permitidas");
                return;
            }
        }

        String num = esProductoSinFe(fila) ? "-1" : "0";
        actualizarVolumenDetalleNP(fila, pk);
        try {
            String usuario = dataUser.getUser().getNombrever().trim().replace(" ", "");
            URL u = new URL(Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                    + "ec.com.infinity.modelo.factura/crearFdirecta?"
                    + "codigoabastecedora=" + pk.getCodigoabastecedora()
                    + "&codigocomercializadora=" + pk.getCodigocomercializadora()
                    + "&numeronotapedido=" + fila.getNumeroNotaPedido()
                    + "&numero=" + num
                    + "&codigousuario=" + usuario);
            HttpURLConnection connection = (HttpURLConnection) u.openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("PUT");
            connection.setRequestProperty("Content-type", "application/json");
            connection.connect();

            int code = connection.getResponseCode();
            InputStream is = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            StringBuilder sb = new StringBuilder();
            if (is != null) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
                    String tmp;
                    while ((tmp = br.readLine()) != null) {
                        sb.append(tmp);
                    }
                }
            }

            if (code == 200) {
                String numeroFactura = "";
                JSONArray retorno = new JSONObject(sb.toString()).getJSONArray("retorno");
                for (int i = 0; i < retorno.length(); i++) {
                    if (!retorno.isNull(i)) {
                        JSONObject factura = retorno.getJSONObject(i).getJSONObject("factura");
                        numeroFactura = factura.getJSONObject("facturaPK").getString("numero");
                    }
                }
                if (numeroFactura.trim().isEmpty()) {
                    numeroFactura = consultarNumeroFacturaNP(ps, fila.getNumeroNotaPedido());
                }
                fila.setNumeroFactura(numeroFactura.trim());
                if (ps != null && ps.getPrepedido() != null && ps.getPrepedido().getPrepedidoPK() != null) {
                    mapaFacturasPorPrepedido.put(clavePrepedido(ps), numeroFactura.trim());
                    ps.getPrepedido().setNumerofacturasri(numeroFactura.trim());
                    ps.getPrepedido().setFacturada("SI");
                }
                this.dialogo(FacesMessage.SEVERITY_INFO, "FACTURA REGISTRADA EXITOSAMENTE");
            } else if (code == 299) {
                String mensajeError = "";
                try {
                    JSONArray retorno = new JSONObject(sb.toString()).getJSONArray("retorno");
                    for (int i = 0; i < retorno.length(); i++) {
                        if (!retorno.isNull(i)) {
                            mensajeError = retorno.getString(i);
                        }
                    }
                } catch (Exception ex) {
                    mensajeError = sb.toString();
                }
                this.dialogo(FacesMessage.SEVERITY_ERROR,
                        "ERROR AL REGISTRAR FACTURA sobre la NP: " + fila.getNumeroNotaPedido() + " " + mensajeError);
            } else {
                System.out.println("FT:: crearFdirecta HTTP " + code + " URL: " + u + " BODY: " + sb);
                this.dialogo(FacesMessage.SEVERITY_ERROR,
                        "ERROR AL REGISTRAR FACTURA sobre la NP: " + fila.getNumeroNotaPedido() + " (HTTP " + code
                                + ")");
            }
        } catch (Exception e) {
            this.dialogo(FacesMessage.SEVERITY_ERROR,
                    "ERROR AL REGISTRAR FACTURA sobre la NP: " + fila.getNumeroNotaPedido());
            e.printStackTrace(System.out);
        }
    }

    /**
     * Equivale a obtenerDetalleNotaPedidoF + actualizarVolumenFactura de
     * facturacionDirectaBean: deja el volumen autorizado en el detalle de la NP.
     */
    private void actualizarVolumenDetalleNP(FilaGenerarFactura fila, PrepedidoPK pk) {
        try {
            String generico = fila.getDetalle().getProducto().getCodigo();
            List<String> candidatos = new ArrayList<>();
            if (listaProductosClienteModal != null) {
                for (Producto p : listaProductosClienteModal) {
                    if (p != null && generico != null && generico.equals(p.getProductogenerico())) {
                        candidatos.add(p.getCodigo());
                    }
                }
            }
            String codMedida = "01";
            if (fila.getDetalle().getDetalleprepedidoPK() != null
                    && fila.getDetalle().getDetalleprepedidoPK().getCodigomedida() != null) {
                codMedida = fila.getDetalle().getDetalleprepedidoPK().getCodigomedida();
            }
            String base = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                    + "ec.com.infinity.modelo.detallenotapedido/porId";
            for (String codProd : candidatos) {
                URL g = new URL(base + "?codigoabastecedora=" + pk.getCodigoabastecedora()
                        + "&codigocomercializadora=" + pk.getCodigocomercializadora()
                        + "&numero=" + fila.getNumeroNotaPedido()
                        + "&codigoproducto=" + codProd + "&codigomedida=" + codMedida);
                HttpURLConnection c = (HttpURLConnection) g.openConnection();
                c.setRequestMethod("GET");
                c.setRequestProperty("Accept", "application/json");
                if (c.getResponseCode() != 200) {
                    continue;
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                    String tmp;
                    while ((tmp = br.readLine()) != null) {
                        sb.append(tmp);
                    }
                }
                JSONArray retorno = new JSONObject(sb.toString()).getJSONArray("retorno");
                if (retorno.isEmpty() || retorno.isNull(0)) {
                    continue;
                }
                JSONObject det = retorno.getJSONObject(0);
                JSONObject detPk = det.getJSONObject("detallenotapedidoPK");
                JSONObject med = det.getJSONObject("medida");
                JSONObject prod = det.getJSONObject("producto");
                String usr = dataUser.getUser().getNombrever();

                ec.com.infinityone.modelo.Medida medida = new ec.com.infinityone.modelo.Medida();
                medida.setAbreviacion(med.getString("abreviacion"));
                medida.setActivo(med.getBoolean("activo"));
                medida.setCodigo(med.getString("codigo"));
                medida.setNombre(med.getString("nombre"));
                medida.setUsuarioactual(usr);
                ec.com.infinityone.modelo.Producto producto = new ec.com.infinityone.modelo.Producto();
                producto.setCodigo(prod.getString("codigo"));
                producto.setNombre(prod.getString("nombre"));
                ec.com.infinityone.modelo.DetallenotapedidoPK dpk = new ec.com.infinityone.modelo.DetallenotapedidoPK();
                dpk.setCodigoabastecedora(detPk.getString("codigoabastecedora"));
                dpk.setCodigocomercializadora(detPk.getString("codigocomercializadora"));
                dpk.setCodigomedida(detPk.getString("codigomedida"));
                dpk.setCodigoproducto(detPk.getString("codigoproducto"));
                dpk.setNumero(detPk.getString("numero"));
                ec.com.infinityone.modelo.Detallenotapedido d = new ec.com.infinityone.modelo.Detallenotapedido();
                d.setDetallenotapedidoPK(dpk);
                d.setMedida(medida);
                d.setProducto(producto);
                d.setUsuarioactual(usr);
                d.setVolumennaturalautorizado(fila.getDetalle().getVolumennaturalautorizado());
                d.setVolumennaturalrequerido(det.getBigDecimal("volumennaturalrequerido"));
                d.setCompartimento1(det.getBigDecimal("compartimento1"));
                d.setCompartimento2(det.getBigDecimal("compartimento2"));
                d.setCompartimento3(det.getBigDecimal("compartimento3"));
                d.setCompartimento4(det.getBigDecimal("compartimento4"));
                d.setCompartimento5(det.getBigDecimal("compartimento5"));
                d.setCompartimento6(det.getBigDecimal("compartimento6"));
                d.setCompartimento7(det.getBigDecimal("compartimento7"));
                d.setCompartimento8(det.getBigDecimal("compartimento8"));
                d.setCompartimento9(det.getBigDecimal("compartimento9"));
                d.setCompartimento10(det.getBigDecimal("compartimento10"));
                d.setSelloinicial(det.getInt("selloinicial"));
                d.setSellofinal(det.getInt("sellofinal"));

                HttpURLConnection p = (HttpURLConnection) new URL(base).openConnection();
                p.setDoOutput(true);
                p.setRequestMethod("PUT");
                p.setRequestProperty("Content-type", "application/json");
                try (DataOutputStream out = new DataOutputStream(p.getOutputStream())) {
                    out.write(new ObjectMapper().writeValueAsString(d).getBytes("UTF-8"));
                    out.flush();
                }
                System.out.println("FT:: PUT detallenotapedido HTTP " + p.getResponseCode());
                return;
            }
            System.out.println("FT:: No se encontró detallenotapedido para NP " + fila.getNumeroNotaPedido());
        } catch (Exception e) {
            e.printStackTrace(System.out);
        }
    }

    private String escaparJs(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"")
                .replace("\r", " ").replace("\n", " ").replace("<", "\\x3C");
    }

    private void hidratarEntidadesDesdeListas(Prepedido prep) {
        if (prep == null)
            return;

        if (prep.getComercializadora() != null && listaComercializadora != null) {
            for (ec.com.infinityone.bean.actorcomercial.ComercializadoraBean bean : listaComercializadora) {
                if (bean.getCodigo().equals(prep.getComercializadora().getCodigo())) {
                    prep.getComercializadora()
                            .setNombre(bean.getNombreCorto() != null ? bean.getNombreCorto() : bean.getNomRepLegal());
                    prep.getComercializadora().setRuc(bean.getRuc());
                    // prep.getComercializadora().setDireccion(bean.getDireccion() != null ?
                    // bean.getDireccion() : "S/N");
                    if (bean.getAmbienteSri() != null && !bean.getAmbienteSri().isEmpty())
                        prep.getComercializadora().setAmbientesri(bean.getAmbienteSri().charAt(0));
                    prep.getComercializadora().setEsagenteretencion(bean.isEsAgRetencion());
                    prep.getComercializadora().setEscontribuyenteespacial(bean.getEsContriEspecial());
                    if (bean.getTipoEmision() != null && !bean.getTipoEmision().isEmpty())
                        prep.getComercializadora().setTipoemision(bean.getTipoEmision().charAt(0));
                    prep.getComercializadora().setObligadocontabilidad(bean.isObContabilidad() ? "SI" : "NO");
                    prep.getComercializadora().setEstablecimientofac(bean.getEstabFac());
                    prep.getComercializadora().setPuntoventafac(bean.getPvFac());
                    prep.getComercializadora().setClavewsepp(bean.getClaveWsepp() != null ? bean.getClaveWsepp() : "");
                    prep.getComercializadora().setGenerapedidodirecto(bean.isGenerapedidodirecto());
                    prep.getComercializadora().setPrefijonpe(bean.getPrefijoNpe());
                    break;
                }
            }
        }

        if (prep.getCodigocliente() != null && listaClientes != null) {
            String codCli = prep.getCodigocliente().getClientePK().getCodigo();
            for (Cliente c : listaClientes) {
                if (c.getClientePK() != null && c.getClientePK().getCodigo().equals(codCli)) {
                    prep.getCodigocliente().setNombre(c.getNombre());
                    prep.getCodigocliente().setRuc(c.getRuc());
                    prep.getCodigocliente().setCorreo1(c.getCorreo1());
                    prep.getCodigocliente().setTelefono1(c.getTelefono1());
                    prep.getCodigocliente().setDireccion(c.getDireccion());
                    prep.getCodigocliente().setTipoplazocredito(c.getTipoplazocredito());
                    break;
                }
            }
        }
    }

    public void procesarGenerarNotaFila(FilaGenerarNota fila) {
        if (fila == null || fila.getPrepedidoSolicitud() == null) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se encontró el detalle de la fila.");
            return;
        }

        String codProductoCliente = fila.getCodigoProductoClienteSeleccionado();
        if (codProductoCliente == null || codProductoCliente.isEmpty()) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Debe seleccionar un producto cliente.");
            return;
        }

        PrepedidoSolicitud ps = fila.getPrepedidoSolicitud();
        Prepedido prep = ps.getPrepedido();
        Detalleprepedido detPrep = fila.getDetalle();

        hidratarEntidadesDesdeListas(prep);

        if (detPrep.getVolumennaturalautorizado() == null
                || detPrep.getVolumennaturalautorizado().compareTo(BigDecimal.ZERO) <= 0) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se puede generar una Nota de Pedido con volumen cero.");
            return;
        }

        try {
            ec.com.infinityone.modelo.Notapedido np = new ec.com.infinityone.modelo.Notapedido();
            ec.com.infinityone.modelo.NotapedidoPK npPK = new ec.com.infinityone.modelo.NotapedidoPK();
            String fallbackUser = (dataUser != null && dataUser.getUser() != null
                    && dataUser.getUser().getNombrever() != null && !dataUser.getUser().getNombrever().trim().isEmpty())
                            ? dataUser.getUser().getNombrever()
                            : "ADMIN";

            npPK.setNumero("");
            npPK.setCodigoabastecedora(prep.getPrepedidoPK().getCodigoabastecedora());
            npPK.setCodigocomercializadora(prep.getPrepedidoPK().getCodigocomercializadora());
            np.setNotapedidoPK(npPK);

            np.setCodigoterminal(prep.getCodigoterminal());
            if (prep.getCodigoterminal() != null && prep.getCodigoterminal().getUsuarioactual() == null) {
                prep.getCodigoterminal().setUsuarioactual(fallbackUser);
            }
            np.setCodigocliente(prep.getCodigocliente());
            if (prep.getCodigocliente() != null && prep.getCodigocliente().getClientePK() != null) {
                if (prep.getCodigocliente().getClientePK().getCodigocomercializadora() == null) {
                    prep.getCodigocliente().getClientePK()
                            .setCodigocomercializadora(prep.getPrepedidoPK().getCodigocomercializadora());
                }
                if (prep.getCodigocliente().getUsuarioactual() == null) {
                    prep.getCodigocliente().setUsuarioactual(fallbackUser);
                }
                np.setCodigoclienteId(prep.getCodigocliente().getClientePK().getCodigo());
            } else {
                np.setCodigoclienteId(prep.getCodigoclienteId() != null ? prep.getCodigoclienteId() : "");
            }
            ec.com.infinityone.modelo.Banco banco = prep.getCodigobanco();
            if (banco == null || banco.getCodigo() == null || banco.getCodigo().isEmpty()) {
                // Intentar resolver desde el codigobancodebito del cliente
                String codBancoDebito = (prep.getCodigocliente() != null)
                        ? prep.getCodigocliente().getCodigobancodebito()
                        : null;
                if (codBancoDebito != null && !codBancoDebito.isEmpty() && listaBancos != null) {
                    for (ec.com.infinityone.modelo.Banco b : listaBancos) {
                        if (codBancoDebito.equals(b.getCodigo())) {
                            banco = b;
                            break;
                        }
                    }
                }
                // Si aún es null, usar el primer banco disponible
                if (banco == null && listaBancos != null && !listaBancos.isEmpty()) {
                    banco = listaBancos.get(0);
                }
            }
            if (banco != null && banco.getUsuarioactual() == null) {
                banco.setUsuarioactual(fallbackUser);
            }
            np.setCodigobanco(banco);
            if (prep.getComercializadora() != null && prep.getComercializadora().getUsuarioactual() == null) {
                prep.getComercializadora().setUsuarioactual(fallbackUser);
            }
            np.setComercializadora(prep.getComercializadora());

            ec.com.infinityone.modelo.Abastecedora abas = prep.getAbastecedora();
            if (abas == null) {
                abas = new ec.com.infinityone.modelo.Abastecedora();
                abas.setCodigo(prep.getPrepedidoPK().getCodigoabastecedora());
            }
            np.setAbastecedora(abas);

            np.setActiva(true);
            np.setFacturada("NO");

            SimpleDateFormat sdfIn = new SimpleDateFormat("yyyy/MM/dd");
            SimpleDateFormat sdfOut = new SimpleDateFormat("yyyy-MM-dd'T'11:00:00'Z'");

            Date fVenta = null;
            Date fDespacho = null;
            try {
                fVenta = sdfIn.parse(prep.getFechaventa());
                fDespacho = sdfIn.parse(prep.getFechadespacho());
                np.setFechaventa(sdfOut.format(fVenta));
                np.setFechadespacho(sdfOut.format(fDespacho));
            } catch (Exception e) {
                // Fallback a los valores originales
                np.setFechaventa(prep.getFechaventa());
                np.setFechadespacho(prep.getFechadespacho());
            }

            np.setCodigoautotanque(prep.getCodigoautotanque());
            np.setCedulaconductor(prep.getCedulaconductor());
            np.setNumerofacturasri("0");
            np.setRespuestageneracionoeepp(
                    prep.getRespuestageneracionoeepp() != null ? prep.getRespuestageneracionoeepp() : "");
            np.setAdelantar(prep.isAdelantar());
            np.setRespuestaanulacionoeepp(
                    prep.getRespuestaanulacionoeepp() != null ? prep.getRespuestaanulacionoeepp() : "");
            np.setTramaenviadagoe(prep.getTramaenviadagoe() != null ? prep.getTramaenviadagoe() : "");
            np.setTramarecibidagoe(prep.getTramarecibidagoe() != null ? prep.getTramarecibidagoe() : "");
            np.setTramarenviadaaoe(prep.getTramarenviadaaoe() != null ? prep.getTramarenviadaaoe() : "");
            np.setTramarecibidaaoe(prep.getTramarecibidaaoe() != null ? prep.getTramarecibidaaoe() : "");
            np.setUsuarioactual(
                    (prep.getUsuarioactual() != null && !prep.getUsuarioactual().trim().isEmpty())
                            ? prep.getUsuarioactual()
                            : fallbackUser);

            Boolean generaDirecto = false;
            if (prep.getComercializadora() != null && prep.getComercializadora().getGenerapedidodirecto() != null) {
                generaDirecto = prep.getComercializadora().getGenerapedidodirecto();
            } else {
                generaDirecto = resolverGeneraPedidoDirecto(prep.getPrepedidoPK().getCodigocomercializadora());
            }

            String prefijoNP = prep.getPrefijo();
            if (prefijoNP == null || prefijoNP.trim().isEmpty()) {
                prefijoNP = resolverPrefijoComercializadora(prep.getPrepedidoPK().getCodigocomercializadora());
            }
            np.setPrefijo(prefijoNP != null ? prefijoNP : "");
            np.setObservacion("PREPEDIDO-" + prep.getPrepedidoPK().getNumero());

            ec.com.infinityone.modelo.Detallenotapedido detNP = new ec.com.infinityone.modelo.Detallenotapedido();
            ec.com.infinityone.modelo.DetallenotapedidoPK detNPK = new ec.com.infinityone.modelo.DetallenotapedidoPK();

            detNPK.setNumero("");
            detNPK.setCodigoabastecedora(prep.getPrepedidoPK().getCodigoabastecedora());
            detNPK.setCodigocomercializadora(prep.getPrepedidoPK().getCodigocomercializadora());
            detNPK.setCodigoproducto(codProductoCliente);
            String codigoMedida = "01";
            if (detPrep.getDetalleprepedidoPK() != null && detPrep.getDetalleprepedidoPK().getCodigomedida() != null) {
                codigoMedida = detPrep.getDetalleprepedidoPK().getCodigomedida();
            } else if (detPrep.getMedida() != null && detPrep.getMedida().getCodigo() != null) {
                codigoMedida = detPrep.getMedida().getCodigo();
            }

            detNPK.setCodigomedida(codigoMedida);

            detNP.setDetallenotapedidoPK(detNPK);

            ec.com.infinityone.modelo.Producto prodFinal = new ec.com.infinityone.modelo.Producto(codProductoCliente);
            for (ec.com.infinityone.modelo.Producto p : fila.getListaProductosFiltrada()) {
                if (p.getCodigo().equals(codProductoCliente)) {
                    prodFinal = p;
                    break;
                }
            }
            detNP.setProducto(prodFinal);

            ec.com.infinityone.modelo.Medida medida = new ec.com.infinityone.modelo.Medida();
            medida.setCodigo(codigoMedida);
            detNP.setMedida(medida);

            detNP.setVolumennaturalrequerido(
                    detPrep.getVolumennaturalrequerido() != null ? detPrep.getVolumennaturalrequerido()
                            : java.math.BigDecimal.ZERO);
            detNP.setVolumennaturalautorizado(
                    detPrep.getVolumennaturalautorizado() != null ? detPrep.getVolumennaturalautorizado()
                            : java.math.BigDecimal.ZERO);
            detNP.setUsuarioactual(fallbackUser);
            detNP.setCompartimento1(BigDecimal.ZERO);
            detNP.setCompartimento2(BigDecimal.ZERO);
            detNP.setCompartimento3(BigDecimal.ZERO);
            detNP.setCompartimento4(BigDecimal.ZERO);
            detNP.setCompartimento5(BigDecimal.ZERO);
            detNP.setCompartimento6(BigDecimal.ZERO);
            detNP.setCompartimento7(BigDecimal.ZERO);
            detNP.setCompartimento8(BigDecimal.ZERO);
            detNP.setCompartimento9(BigDecimal.ZERO);
            detNP.setCompartimento10(BigDecimal.ZERO);
            detNP.setSelloinicial(Integer.valueOf("0"));
            detNP.setSellofinal(Integer.valueOf("0"));

            ec.com.infinityone.modelo.EnvioPedido envioPedido = new ec.com.infinityone.modelo.EnvioPedido();
            envioPedido.setNotapedido(np);
            envioPedido.setDetalle(detNP);

            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim();
            if (prep.getComercializadora() != null && Boolean.TRUE.equals(generaDirecto)) {
                direcc += "ec.com.infinity.modelo.notapedido/crearyenviar";
            } else {
                direcc += "ec.com.infinity.modelo.notapedido";
            }
            System.out.println("FT:: URL notapedido: " + direcc);
            URL url = new URL(direcc);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-type", "application/json");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);

            OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream());
            ObjectMapper mapper = new ObjectMapper();
            String jsonStr = mapper.writeValueAsString(envioPedido);
            System.out.println("FT:: JSON a enviar crearyenviar: " + jsonStr);

            try (DataOutputStream out = new DataOutputStream(connection.getOutputStream())) {
                out.write(jsonStr.getBytes("UTF-8"));
                out.flush();
            }

            StringBuilder contentBuilder = new StringBuilder();
            if (connection.getResponseCode() >= 400) {
                InputStream errorStream = connection.getErrorStream();
                if (errorStream != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(errorStream, "UTF-8"))) {
                        String tmp;
                        while ((tmp = br.readLine()) != null) {
                            contentBuilder.append(tmp);
                        }
                    }
                }
                String errStr = contentBuilder.toString();
                this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR HTTP " + connection.getResponseCode() + ": " + errStr);
                return;
            } else {
                try (InputStreamReader isr = new InputStreamReader(connection.getInputStream(), "UTF-8");
                        BufferedReader br = new BufferedReader(isr)) {
                    String tmp;
                    while ((tmp = br.readLine()) != null) {
                        contentBuilder.append(tmp);
                    }
                }
            }

            String respuesta = contentBuilder.toString();
            System.out.println("FT:: RESPUESTA BACKEND NOTAPEDIDO: " + respuesta);
            JSONObject objetoJson = new JSONObject(respuesta);
            String devMsg = objetoJson.optString("developerMessage", "");
            String numeroNotaPedio = "";
            String tramaGrabada = "";

            if (devMsg != null && !devMsg.isEmpty()) {
                String[] parts = devMsg.split(";");
                if (parts.length > 0) {
                    numeroNotaPedio = parts[0];
                }
                if (parts.length > 1) {
                    tramaGrabada = parts[1];
                }
            }

            // Fallback en caso de que el backend haya cambiado y envíe el objeto en
            // "retorno"
            if (numeroNotaPedio.isEmpty() && objetoJson.has("retorno") && !objetoJson.isNull("retorno")) {
                Object retornoRaw = objetoJson.get("retorno");
                if (retornoRaw instanceof JSONObject) {
                    JSONObject retornoObj = (JSONObject) retornoRaw;
                    if (retornoObj.has("notapedidoPK") && !retornoObj.isNull("notapedidoPK")) {
                        JSONObject npPKObj = retornoObj.getJSONObject("notapedidoPK");
                        if (npPKObj.has("numero") && !npPKObj.isNull("numero")) {
                            numeroNotaPedio = npPKObj.getString("numero");
                        }
                    }
                }
            }

            if ((connection.getResponseCode() == 200 || connection.getResponseCode() == 201)
                    && !numeroNotaPedio.isEmpty()) {
                fila.setNumeroNotaPedidoGenerada(numeroNotaPedio);
                fila.getPrepedidoSolicitud().setNumeroNotaPedidoGenerada(numeroNotaPedio);
                if (fila.getDetalle() != null) {
                    fila.getDetalle().setNumeronp(numeroNotaPedio);
                }
                this.dialogo(FacesMessage.SEVERITY_INFO, "NOTA DE PEDIDO REGISTRADA EXITOSAMENTE: " + numeroNotaPedio);

                if (prep.getComercializadora() != null) {
                    System.out.println("FT:: getGenerapedidodirecto: " + generaDirecto);
                } else {
                    System.out.println("FT:: comercializadora es NULL");
                }
                System.out.println("FT:: tramaGrabada: " + tramaGrabada);

                if (prep.getComercializadora() != null
                        && Boolean.TRUE.equals(generaDirecto)
                        && !tramaGrabada.isEmpty()) {
                    envioPedido.getNotapedido().getNotapedidoPK().setNumero(numeroNotaPedio);
                    envioPedido.getNotapedido().setTramaenviadagoe(tramaGrabada);
                    enviarOrdenEntreEpp(envioPedido, tramaGrabada);
                }
            } else {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR AL REGISTRAR NOTA DE PEDIDO");
            }

        } catch (Exception e) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR AL PROCESAR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String getErrorStreamContent(HttpURLConnection connection) {
        StringBuilder content = new StringBuilder();
        try (java.io.InputStream errorStream = connection.getErrorStream()) {
            if (errorStream != null) {
                try (java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(errorStream))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        content.append(line);
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return content.toString();
    }

    public void enviarOrdenEntreEpp(ec.com.infinityone.modelo.EnvioPedido envioPedido, String trama) {
        String codigoabastecedora = envioPedido.getNotapedido().getAbastecedora().getCodigo();
        String codigocomercializadora = envioPedido.getNotapedido().getComercializadora().getCodigo();
        String numero = envioPedido.getNotapedido().getNotapedidoPK().getNumero();
        String cadena = trama;
        try {
            String codigoPetroGenerado = "";
            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim() + "ec.com.infinity.modelo.notapedido/envio";
            URL url = new URL(direcc);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setDoOutput(true);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-type", "application/json");

            OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream());
            JSONObject obj = new JSONObject();
            obj.put("codigoabastecedora", codigoabastecedora);
            obj.put("codigocomercializadora", codigocomercializadora);
            obj.put("numero", numero);
            obj.put("cadena", cadena);
            writer.write(obj.toString());
            writer.close();

            InputStreamReader reader = new InputStreamReader(connection.getInputStream());
            BufferedReader br = new BufferedReader(reader);
            String tmp = null;
            String resp = "";
            while ((tmp = br.readLine()) != null) {
                resp += tmp;
            }
            JSONObject objetoJson = new JSONObject(resp);
            JSONArray retorno = objetoJson.getJSONArray("retorno");
            for (int indice = 0; indice < retorno.length(); indice++) {
                if (!retorno.isNull(indice)) {
                    codigoPetroGenerado = retorno.getString(indice);
                }
            }

            if (connection.getResponseCode() == 200) {
                if (codigoPetroGenerado.substring(0, 2).equals("00")) {
                    this.dialogo(FacesMessage.SEVERITY_INFO,
                            "ORDEN ENVIADA A PETRO. RESPUESTA: 00 RECIBIDA CORRECTAMENTE!");
                } else {
                    this.dialogo(FacesMessage.SEVERITY_ERROR, "ORDEN ENVIADA A PETRO. RESPUESTA: "
                            + codigoPetroGenerado.substring(0, 2) + " NO HA SIDO RECIBIDA!");
                }
            } else {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR: NO SE HA PODIDO ENVIAR LA ORDEN A PETROECUADOR");
            }
        } catch (Throwable e) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR: NO SE HA PODIDO ENVIAR LA ORDEN A PETROECUADOR");
            e.printStackTrace();
        }
    }

    public void anularPrepedido() {
        try {
            if (this.envNP == null || this.envNP.getDetalle() == null || this.envNP.getDetalle().isEmpty()) {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "No se encontró el detalle del prepedido para anular.");
                return;
            }

            boolean todosExitosos = true;
            StringBuilder errores = new StringBuilder();

            for (ec.com.infinityone.modelo.Detalleprepedido detalle : this.envNP.getDetalle()) {
                Boolean estadoAnterior = detalle.getActivo();
                detalle.setActivo(false);

                if (detalle.getCompartimento1() == null)
                    detalle.setCompartimento1(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento2() == null)
                    detalle.setCompartimento2(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento3() == null)
                    detalle.setCompartimento3(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento4() == null)
                    detalle.setCompartimento4(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento5() == null)
                    detalle.setCompartimento5(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento6() == null)
                    detalle.setCompartimento6(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento7() == null)
                    detalle.setCompartimento7(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento8() == null)
                    detalle.setCompartimento8(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento9() == null)
                    detalle.setCompartimento9(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento10() == null)
                    detalle.setCompartimento10(java.math.BigDecimal.ZERO);
                if (detalle.getSelloinicial() == null)
                    detalle.setSelloinicial(0);
                if (detalle.getSellofinal() == null)
                    detalle.setSellofinal(0);

                if (detalle.getUsuarioactual() == null || detalle.getUsuarioactual().isEmpty()) {
                    detalle.setUsuarioactual(
                            dataUser != null && dataUser.getUser() != null ? dataUser.getUser().getNombrever()
                                    : "ADMIN");
                }

                String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                        + "ec.com.infinity.modelo.detalleprepedido/porId";
                URL url = new URL(direcc);

                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoOutput(true);
                connection.setRequestMethod("PUT");
                connection.setRequestProperty("Content-type", "application/json");

                JSONObject jsonPayload = new JSONObject();
                JSONObject pkJson = new JSONObject();
                pkJson.put("codigoabastecedora", this.envNP.getPrepedido().getPrepedidoPK().getCodigoabastecedora());
                pkJson.put("codigocomercializadora",
                        this.envNP.getPrepedido().getPrepedidoPK().getCodigocomercializadora());
                pkJson.put("numero", this.envNP.getPrepedido().getPrepedidoPK().getNumero());
                pkJson.put("codigoproducto", detalle.getProducto().getCodigo());

                String codigoMedida = "01";
                if (detalle.getDetalleprepedidoPK() != null
                        && detalle.getDetalleprepedidoPK().getCodigomedida() != null) {
                    codigoMedida = detalle.getDetalleprepedidoPK().getCodigomedida();
                }
                pkJson.put("codigomedida", codigoMedida);
                jsonPayload.put("detalleprepedidoPK", pkJson);

                jsonPayload.put("volumennaturalrequerido",
                        detalle.getVolumennaturalrequerido() != null ? detalle.getVolumennaturalrequerido()
                                : java.math.BigDecimal.ZERO);
                jsonPayload.put("volumennaturalautorizado",
                        detalle.getVolumennaturalautorizado() != null ? detalle.getVolumennaturalautorizado()
                                : java.math.BigDecimal.ZERO);

                jsonPayload.put("usuarioactual", detalle.getUsuarioactual());

                jsonPayload.put("selloinicial", detalle.getSelloinicial());
                jsonPayload.put("sellofinal", detalle.getSellofinal());
                jsonPayload.put("compartimento1", detalle.getCompartimento1());
                jsonPayload.put("compartimento2", detalle.getCompartimento2());
                jsonPayload.put("compartimento3", detalle.getCompartimento3());
                jsonPayload.put("compartimento4", detalle.getCompartimento4());
                jsonPayload.put("compartimento5", detalle.getCompartimento5());
                jsonPayload.put("compartimento6", detalle.getCompartimento6());
                jsonPayload.put("compartimento7", detalle.getCompartimento7());
                jsonPayload.put("compartimento8", detalle.getCompartimento8());
                jsonPayload.put("compartimento9", detalle.getCompartimento9());
                jsonPayload.put("compartimento10", detalle.getCompartimento10());

                JSONObject medidaJson = new JSONObject();
                medidaJson.put("codigo", codigoMedida);
                jsonPayload.put("medida", medidaJson);

                JSONObject productoJson = new JSONObject();
                productoJson.put("codigo", detalle.getProducto().getCodigo());
                JSONObject areaMercadeoJson = new JSONObject();
                areaMercadeoJson.put("codigo", "01");
                productoJson.put("codigoareamercadeo", areaMercadeoJson);
                jsonPayload.put("producto", productoJson);

                jsonPayload.put("activo", detalle.getActivo());

                if (detalle.getNotapedidobco() != null) {
                    jsonPayload.put("notapedidobco", detalle.getNotapedidobco());
                }
                if (detalle.getAutorizado() != null) {
                    jsonPayload.put("autorizado", detalle.getAutorizado());
                }
                if (detalle.getNumeronp() != null) {
                    jsonPayload.put("numeronp", detalle.getNumeronp());
                }

                String jsonStr = jsonPayload.toString();

                try (java.io.OutputStreamWriter out = new java.io.OutputStreamWriter(connection.getOutputStream(),
                        "UTF-8")) {
                    out.write(jsonStr);
                    out.flush();
                }

                if (connection.getResponseCode() == 200 || connection.getResponseCode() == 204) {
                    // Éxito
                } else {
                    todosExitosos = false;
                    String errorInfo = getErrorStreamContent(connection);
                    errores.append("Error prod ").append(detalle.getProducto().getCodigo()).append(": HTTP ")
                            .append(connection.getResponseCode()).append(". ");
                    System.out.println("FT:: ERROR EN anularPrepedido RESPONSECODE " + connection.getResponseCode());
                    // Revertir estado si falló
                    detalle.setActivo(estadoAnterior);
                }
            }

            if (todosExitosos) {
                limpiarBorradoresPrepedido(this.envNP);
                this.dialogo(FacesMessage.SEVERITY_INFO, "REGISTROS ANULADOS EXITOSAMENTE");
            } else {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR PARCIAL AL ANULAR: " + errores.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error al anular: " + e.getMessage());
        }
    }

    public void generarNpBanco(PrepedidoSolicitud envNP) {
        if (envNP == null || envNP.getDetalle() == null || envNP.getDetalle().isEmpty()) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se encontró el detalle del prepedido para el banco.");
            return;
        }

        // Solo se procesa si TODOS los detalles están ACTIVOS y AUTORIZADOS
        if (!envNP.isDetallesActivosYAutorizados()) {
            this.dialogo(FacesMessage.SEVERITY_WARN, "Esta solicitud NO está AUTORIZADA!. NO se puede procesar!");
            return;
        }

        try {
            boolean allSuccess = true;
            for (ec.com.infinityone.modelo.Detalleprepedido detalle : envNP.getDetalle()) {
                detalle.setNotapedidobco(true);

                if (detalle.getCompartimento1() == null)
                    detalle.setCompartimento1(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento2() == null)
                    detalle.setCompartimento2(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento3() == null)
                    detalle.setCompartimento3(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento4() == null)
                    detalle.setCompartimento4(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento5() == null)
                    detalle.setCompartimento5(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento6() == null)
                    detalle.setCompartimento6(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento7() == null)
                    detalle.setCompartimento7(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento8() == null)
                    detalle.setCompartimento8(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento9() == null)
                    detalle.setCompartimento9(java.math.BigDecimal.ZERO);
                if (detalle.getCompartimento10() == null)
                    detalle.setCompartimento10(java.math.BigDecimal.ZERO);
                if (detalle.getSelloinicial() == null)
                    detalle.setSelloinicial(0);
                if (detalle.getSellofinal() == null)
                    detalle.setSellofinal(0);
                if (detalle.getUsuarioactual() == null || detalle.getUsuarioactual().isEmpty()) {
                    detalle.setUsuarioactual(
                            dataUser != null && dataUser.getUser() != null ? dataUser.getUser().getNombrever()
                                    : "ADMIN");
                }

                String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                        + "ec.com.infinity.modelo.detalleprepedido/porId";
                URL url = new URL(direcc);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoOutput(true);
                connection.setRequestMethod("PUT");
                connection.setRequestProperty("Content-type", "application/json");

                JSONObject jsonPayload = new JSONObject();
                JSONObject pkJson = new JSONObject();
                pkJson.put("codigoabastecedora", envNP.getPrepedido().getPrepedidoPK().getCodigoabastecedora());
                pkJson.put("codigocomercializadora", envNP.getPrepedido().getPrepedidoPK().getCodigocomercializadora());
                pkJson.put("numero", envNP.getPrepedido().getPrepedidoPK().getNumero());
                pkJson.put("codigoproducto", detalle.getProducto().getCodigo());

                String codigoMedida = "01";
                if (detalle.getDetalleprepedidoPK() != null
                        && detalle.getDetalleprepedidoPK().getCodigomedida() != null) {
                    codigoMedida = detalle.getDetalleprepedidoPK().getCodigomedida();
                }
                pkJson.put("codigomedida", codigoMedida);
                jsonPayload.put("detalleprepedidoPK", pkJson);

                jsonPayload.put("volumennaturalrequerido",
                        detalle.getVolumennaturalrequerido() != null ? detalle.getVolumennaturalrequerido()
                                : java.math.BigDecimal.ZERO);
                jsonPayload.put("volumennaturalautorizado",
                        detalle.getVolumennaturalautorizado() != null ? detalle.getVolumennaturalautorizado()
                                : java.math.BigDecimal.ZERO);

                jsonPayload.put("usuarioactual", detalle.getUsuarioactual());

                jsonPayload.put("selloinicial", detalle.getSelloinicial());
                jsonPayload.put("sellofinal", detalle.getSellofinal());
                jsonPayload.put("compartimento1", detalle.getCompartimento1());
                jsonPayload.put("compartimento2", detalle.getCompartimento2());
                jsonPayload.put("compartimento3", detalle.getCompartimento3());
                jsonPayload.put("compartimento4", detalle.getCompartimento4());
                jsonPayload.put("compartimento5", detalle.getCompartimento5());
                jsonPayload.put("compartimento6", detalle.getCompartimento6());
                jsonPayload.put("compartimento7", detalle.getCompartimento7());
                jsonPayload.put("compartimento8", detalle.getCompartimento8());
                jsonPayload.put("compartimento9", detalle.getCompartimento9());
                jsonPayload.put("compartimento10", detalle.getCompartimento10());

                JSONObject medidaJson = new JSONObject();
                medidaJson.put("codigo", codigoMedida);
                jsonPayload.put("medida", medidaJson);

                JSONObject productoJson = new JSONObject();
                productoJson.put("codigo", detalle.getProducto().getCodigo());
                JSONObject areaMercadeoJson = new JSONObject();
                areaMercadeoJson.put("codigo", "01");
                productoJson.put("codigoareamercadeo", areaMercadeoJson);
                jsonPayload.put("producto", productoJson);

                jsonPayload.put("activo", envNP.getPrepedido().isActiva());
                jsonPayload.put("notapedidobco", true);

                if (detalle.getAutorizado() != null) {
                    jsonPayload.put("autorizado", detalle.getAutorizado());
                }
                if (detalle.getNumeronp() != null) {
                    jsonPayload.put("numeronp", detalle.getNumeronp());
                }

                String jsonStr = jsonPayload.toString();

                try (java.io.OutputStreamWriter out = new java.io.OutputStreamWriter(connection.getOutputStream(),
                        "UTF-8")) {
                    out.write(jsonStr);
                    out.flush();
                }

                if (connection.getResponseCode() != 200 && connection.getResponseCode() != 204) {
                    allSuccess = false;
                    String errorInfo = getErrorStreamContent(connection);
                    System.out.println("FT:: ERROR EN generarNpBanco RESPONSECODE " + connection.getResponseCode() + " "
                            + errorInfo);
                }
            }

            if (allSuccess) {
                org.primefaces.PrimeFaces.current().executeScript("PF('modalNpBanco').show();");
            } else {
                this.dialogo(FacesMessage.SEVERITY_ERROR, "Hubo un error al procesar uno o más detalles con el banco.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error al generar NP Banco: " + e.getMessage());
        }
    }

    public void enviarData(PrepedidoSolicitud envNP) {
        System.out.println("FT:. " + envNP);
        envioPedidoAuxiliar = envNP;
    }

    public void consultaPrepedidoPorId(PrepedidoSolicitud envNP) {
        try {
            DateFormat date = new SimpleDateFormat("yyyy/MM/dd");
            cliente = new Cliente();

            // String direcc =
            // "https://www.supertech.ec:8443/infinityone1/resources/ec.com.infinity.modelo.prepedido/porId?";
            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim() + "ec.com.infinity.modelo.prepedido/porId?";
            url = new URL(direcc + "codigoabastecedora="
                    + envNP.getPrepedido().getPrepedidoPK().getCodigoabastecedora()
                    + "&codigocomercializadora=" + envNP.getPrepedido().getPrepedidoPK().getCodigocomercializadora()
                    + "&numero=" + envNP.getPrepedido().getPrepedidoPK().getNumero());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            InputStreamReader reader = new InputStreamReader(connection.getInputStream());

            BufferedReader br = new BufferedReader(reader);
            String tmp = null;
            String respuesta = "";
            while ((tmp = br.readLine()) != null) {
                respuesta += tmp;
            }
            JSONObject objetoJson = new JSONObject(respuesta);
            JSONArray retorno = objetoJson.getJSONArray("retorno");
            if (retorno.length() == 0) {
                this.dialogo(FacesMessage.SEVERITY_ERROR,
                        "ERROR AL OBTENER INFORMACIÓN SOBRE LA NOTA DE PEDIDO PARA LA ANULACIÓN");
            } else {

                for (int indice = 0; indice < retorno.length(); indice++) {
                    if (!retorno.isNull(indice)) {
                        JSONObject nt = retorno.getJSONObject(indice);
                        JSONObject ntPK = nt.getJSONObject("prepedidoPK");
                        JSONObject cli = nt.getJSONObject("codigocliente");

                        JSONObject cliPK = cli.getJSONObject("clientePK");

                        JSONObject term = nt.getJSONObject("codigoterminal");
                        JSONObject ban = nt.getJSONObject("codigobanco");
                        JSONObject formPago = cli.getJSONObject("codigoformapago");
                        JSONObject com = nt.getJSONObject("comercializadora");
                        JSONObject abastecedora = nt.getJSONObject("abastecedora");

                        /*----Objeto Abastecedora----*/
                        abas.setCodigo(abastecedora.getString("codigo"));

                        /*----Objeto comercializadora----*/
                        comerc.setCodigo(com.getString("codigo"));
                        comerc.setNombre(com.getString("nombre"));
                        comerc.setRuc(com.getString("ruc"));
                        comerc.setDireccion(com.getString("direccion"));
                        comerc.setAmbientesri(com.getString("ambientesri").charAt(0));
                        comerc.setEsagenteretencion(com.getBoolean("esagenteretencion"));
                        comerc.setEscontribuyenteespacial(com.getString("escontribuyenteespacial"));
                        comerc.setTipoemision(com.getString("tipoemision").charAt(0));
                        comerc.setObligadocontabilidad(com.getString("obligadocontabilidad"));
                        comerc.setEstablecimientofac(com.getString("establecimientofac"));
                        comerc.setPuntoventafac(com.getString("puntoventafac"));
                        comerc.setClavewsepp(com.getString("clavewsepp"));
                        if (!com.isNull("generapedidodirecto")) {
                            comerc.setGenerapedidodirecto(com.getBoolean("generapedidodirecto"));
                        }

                        /*----Objeto Fromapago----*/
                        formap.setCodigo(formPago.getString("codigo"));

                        /*----Objeto Cliente----*/
                        ////// FTFT cliente.setCodigo(cli.getString("codigo"));
                        cliente.setClientePK(new ClientePK());
                        cliente.getClientePK().setCodigocomercializadora(cliPK.getString("codigocomercializadora"));
                        cliente.getClientePK().setCodigo(cliPK.getString("codigo"));

                        cliente.setNombre(cli.getString("nombre"));
                        cliente.setRuc(cli.getString("ruc"));
                        cliente.setCorreo1(cli.getString("correo1"));
                        cliente.setTelefono1(cli.getString("telefono1"));
                        cliente.setDireccion(cli.getString("direccion"));
                        if (!cli.isNull("tipoplazocredito")) {
                            cliente.setTipoplazocredito(cli.getString("tipoplazocredito"));
                        }
                        cliente.setCodigolistaprecio(cli.getLong("codigolistaprecio"));
                        cliente.setCodigoformapago(formap);

                        /*----Objeto Terminal----*/
                        terminalT.setCodigo(term.getString("codigo"));

                        /*----Objeto Banco----*/
                        banco.setCodigo(ban.getString("codigo"));

                        /*----Guardando el cliente, termina y banco en Nota pedido---*/
                        prepedidoAuxiliar.setCodigocliente(cliente);
                        prepedidoAuxiliar.setCodigoterminal(terminalT);
                        prepedidoAuxiliar.setCodigobanco(banco);
                        prepedidoAuxiliar.setComercializadora(comerc);
                        prepedidoAuxiliar.setAbastecedora(abas);
                        if (!nt.isNull("codigoautotanque")) {
                            prepedidoAuxiliar.setCodigoautotanque(nt.getString("codigoautotanque"));
                        } else {
                            prepedidoAuxiliar.setCodigoautotanque("");
                        }
                        if (!nt.isNull("cedulaconductor")) {
                            prepedidoAuxiliar.setCedulaconductor(nt.getString("cedulaconductor"));
                        } else {
                            prepedidoAuxiliar.setCedulaconductor("");
                        }
                        if (!nt.isNull("respuestageneracionoeepp")) {
                            prepedidoAuxiliar.setRespuestageneracionoeepp(nt.getString("respuestageneracionoeepp"));
                        } else {
                            prepedidoAuxiliar.setRespuestageneracionoeepp("");
                        }
                        if (!nt.isNull("observacion")) {
                            prepedidoAuxiliar.setObservacion(nt.getString("observacion"));
                        } else {
                            prepedidoAuxiliar.setObservacion("");
                        }
                        if (!nt.isNull("adelantar")) {
                            prepedidoAuxiliar.setAdelantar(nt.getBoolean("adelantar"));
                        } else {
                            prepedidoAuxiliar.setAdelantar(true);
                        }
                        if (!nt.isNull("respuestaanulacionoeepp")) {
                            prepedidoAuxiliar.setRespuestaanulacionoeepp(nt.getString("respuestaanulacionoeepp"));
                        } else {
                            prepedidoAuxiliar.setRespuestaanulacionoeepp("");
                        }
                        if (!nt.isNull("tramaenviadagoe")) {
                            prepedidoAuxiliar.setTramaenviadagoe(nt.getString("tramaenviadagoe"));
                        } else {
                            prepedidoAuxiliar.setTramaenviadagoe("");
                        }
                        if (!nt.isNull("tramarecibidagoe")) {
                            prepedidoAuxiliar.setTramarecibidagoe(nt.getString("tramarecibidagoe"));
                        } else {
                            prepedidoAuxiliar.setTramarecibidagoe("");
                        }
                        if (!nt.isNull("tramarecibidaaoe")) {
                            prepedidoAuxiliar.setTramarecibidaaoe(nt.getString("tramarecibidaaoe"));
                        } else {
                            prepedidoAuxiliar.setTramarecibidaaoe("");
                        }
                        if (!nt.isNull("tramarecibidaaoe")) {
                            prepedidoAuxiliar.setTramarenviadaaoe(nt.getString("tramarenviadaaoe"));
                        } else {
                            prepedidoAuxiliar.setTramarenviadaaoe("");
                        }

                        prepedidoAuxiliar.setUsuarioactual(nt.getString("usuarioactual"));

                        if (!nt.isNull("prefijo")) {
                            prepedidoAuxiliar.setPrefijo(nt.getString("prefijo"));
                        } else {
                            prepedidoAuxiliar.setPrefijo("");
                        }
                        prepedidoAuxiliar.setProcesar(nt.getBoolean("procesar"));

                        prepedidoAuxiliar.setNumerofacturasri(nt.getString("numerofacturasri"));
                        prepedidoAuxiliarPK.setNumero(ntPK.getString("numero"));
                        prepedidoAuxiliarPK.setCodigoabastecedora(ntPK.getString("codigoabastecedora"));
                        prepedidoAuxiliarPK.setCodigocomercializadora(ntPK.getString("codigocomercializadora"));
                        prepedidoAuxiliar.setPrepedidoPK(prepedidoAuxiliarPK);
                        prepedidoAuxiliarPK = new PrepedidoPK();
                        listDetNP = new ArrayList<>();
                        cliente = new Cliente();
                        banco = new Banco();
                        comerc = new Comercializadora();
                        terminalT = new Terminal();
                        abas = new Abastecedora();
                        formap = new Formapago();
                    }
                }
            }
            if (connection.getResponseCode() >= 200 || connection.getResponseCode() <= 200) {
                PrimeFaces.current().executeScript("PF('deleteProductDialog').show()");
            } else {
                System.out.println(connection.getResponseCode());
                System.out.println(connection.getResponseMessage());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void generarReporte(PrepedidoSolicitud envP) {
        // String path = "C:\\archivos\\Template\\prepedido.jrxml";
        String rutaGuardar = Fichero.getCARPETAREPORTES();
        String path = Fichero.getCARPETAREPORTES() + "/prepedido.jrxml";
        System.out.println("PATH:" + path);
        InputStream file = null;
        try {
            file = new FileInputStream(new File(path));

            JasperReport reporte = JasperCompileManager.compileReport(file);
            BufferedImage image = ImageIO.read(new File(Fichero.getCARPETAREPORTES() + "/logo"
                    + envP.getPrepedido().getPrepedidoPK().getCodigocomercializadora() + ".jpeg"));
            // BufferedImage image = ImageIO.read(new
            // File("C:\\archivos\\Template\\logo.jpg"));
            Map parametro = new HashMap();

            parametro.put("codComer", envP.getPrepedido().getPrepedidoPK().getCodigocomercializadora());
            parametro.put("numeroPrepedido", envP.getPrepedido().getPrepedidoPK().getNumero());
            parametro.put("logo", image);

            // System.out.println("PARAMETROS: " + parametro);
            Connection conexion = conexionJasperBD();

            // System.out.println("CONEXIÃƒÆ’Ã¢â‚¬Å“N: " + conexion);
            JasperPrint print = JasperFillManager.fillReport(reporte, parametro, conexion);

            // File directory = new File("C:\\Archivos");
            File directory = new File(rutaGuardar);
            String nombreDocumento = "reportePrepedido";

            File pdf = File.createTempFile(nombreDocumento + "_", ".pdf", directory);
            JasperExportManager.exportReportToPdfStream(print, new FileOutputStream(pdf));
            File initialFile = new File(pdf.getAbsolutePath());
            InputStream targetStream = new FileInputStream(initialFile);
            // pdfStream = new DefaultStreamedContent();
            pdfStream = new DefaultStreamedContent(targetStream, "application/pdf",
                    nombreDocumento + envP.getPrepedido().getPrepedidoPK().getNumero() + ".pdf");
            // DefaultStreamedContent.builder().contentType("application/pdf").name(nombreDocumento
            // + ".pdf").stream(() -> new FileInputStream(targetStream)).build();
            System.err.print(pdf.getAbsolutePath());
            System.out.println(pdf.getAbsolutePath());
        } catch (Exception ex) {
            // ex.printStackTrace();
            System.out.println("Excepcion: " + ex);
        }
    }

    public void generarReporteAux(PrepedidoSolicitud envP) {
        // String path = "C:\\archivos\\Template\\FormatoPrepedido.jrxml";
        // String subreport = "C:\\archivos\\Template\\prepedido.jrxml";
        String rutaGuardar = Fichero.getCARPETAREPORTES();
        //// ftftft String subreport = Fichero.getCARPETAREPORTES() +
        //// "/prepedido.jrxml";
        String subreport = Fichero.getCARPETAREPORTES() + "/prepedidoext.jrxml";
        String path = Fichero.getCARPETAREPORTES() + "/FormatoPrepedido.jrxml";
        System.out.println("PATH:" + path);
        InputStream file = null;
        try {
            file = new FileInputStream(new File(path));

            JasperReport reporte = JasperCompileManager.compileReport(file);
            JasperReport subreporte = JasperCompileManager.compileReport(subreport);
            BufferedImage image = ImageIO.read(new File(Fichero.getCARPETAREPORTES() + "/logo"
                    + envP.getPrepedido().getPrepedidoPK().getCodigocomercializadora() + ".jpeg"));
            // BufferedImage image = ImageIO.read(new
            // File("C:\\archivos\\Template\\logo.jpg"));
            Map parametro = new HashMap();

            parametro.put("subReporte", subreporte);
            parametro.put("codComer", envP.getPrepedido().getPrepedidoPK().getCodigocomercializadora());
            parametro.put("numeroPrepedido", envP.getPrepedido().getPrepedidoPK().getNumero());
            parametro.put("logo", image);

            // System.out.println("PARAMETROS: " + parametro);
            Connection conexion = conexionJasperBD();

            // System.out.println("CONEXIÃƒÆ’Ã¢â‚¬Å“N: " + conexion);
            JasperPrint print = JasperFillManager.fillReport(reporte, parametro, conexion);

            // File directory = new File("C:\\Archivos");
            File directory = new File(rutaGuardar);
            String nombreDocumento = "reportePrepedido";

            File pdf = File.createTempFile(nombreDocumento + "_", ".pdf", directory);
            JasperExportManager.exportReportToPdfStream(print, new FileOutputStream(pdf));
            File initialFile = new File(pdf.getAbsolutePath());
            InputStream targetStream = new FileInputStream(initialFile);
            // pdfStream = new DefaultStreamedContent();
            pdfStream = new DefaultStreamedContent(targetStream, "application/pdf",
                    nombreDocumento + envP.getPrepedido().getPrepedidoPK().getNumero() + ".pdf");
            // DefaultStreamedContent.builder().contentType("application/pdf").name(nombreDocumento
            // + ".pdf").stream(() -> new FileInputStream(targetStream)).build();
            System.err.print(pdf.getAbsolutePath());
            System.out.println(pdf.getAbsolutePath());
        } catch (Exception ex) {
            // ex.printStackTrace();
            System.out.println("Excepcion: " + ex);
        }
    }

    public void imprimirNotaPedido(PrepedidoSolicitud envP) {
        if (envP == null || envP.getNumeroNotaPedidoGenerada() == null || envP.getNumeroNotaPedidoGenerada().equals("0")
                || envP.getNumeroNotaPedidoGenerada().equals("00") || envP.getNumeroNotaPedidoGenerada().isEmpty()) {
            this.dialogo(FacesMessage.SEVERITY_ERROR, "No se ha generado la nota de pedido para este prepedido.");
            return;
        }
        try {
            String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                    + "ec.com.infinity.modelo.notapedido/poridimpresion?";
            url = new URL(direcc + "codigoabastecedora="
                    + envP.getPrepedido().getPrepedidoPK().getCodigoabastecedora()
                    + "&codigocomercializadora=" + envP.getPrepedido().getPrepedidoPK().getCodigocomercializadora()
                    + "&numero=" + envP.getNumeroNotaPedidoGenerada());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            InputStreamReader reader = new InputStreamReader(connection.getInputStream());
            BufferedReader br = new BufferedReader(reader);
            String tmp = null;
            String respuesta = "";
            while ((tmp = br.readLine()) != null) {
                respuesta += tmp;
            }

            if (connection.getResponseCode() == 200 || connection.getResponseCode() == 201) {
                JSONObject objetoJson = new JSONObject(respuesta);
                JSONArray retorno = objetoJson.getJSONArray("retorno");
                if (retorno.length() > 0) {
                    JSONObject envioPedidoJson = retorno.getJSONObject(0);

                    try {
                        if (envioPedidoJson.has("notapedido") && !envioPedidoJson.isNull("notapedido")) {
                            JSONObject npJson = envioPedidoJson.getJSONObject("notapedido");
                            if (npJson.has("codigocliente") && !npJson.isNull("codigocliente")) {
                                JSONObject cliJson = npJson.getJSONObject("codigocliente");

                                if (cliJson.optJSONObject("codigodireccioninen") != null) {
                                    cliJson.put("codigodireccioninen",
                                            cliJson.getJSONObject("codigodireccioninen").optString("codigo"));
                                }
                                if (cliJson.optJSONObject("codigotipocliente") != null) {
                                    cliJson.put("codigotipocliente",
                                            cliJson.getJSONObject("codigotipocliente").optString("codigo"));
                                }
                                if (cliJson.optJSONObject("codigobancodebito") != null) {
                                    cliJson.put("codigobancodebito",
                                            cliJson.getJSONObject("codigobancodebito").optString("codigo"));
                                }
                            }
                        }

                        if (envioPedidoJson.has("detalle") && !envioPedidoJson.isNull("detalle")) {
                            JSONObject detalleJson = envioPedidoJson.getJSONObject("detalle");
                            if (detalleJson.has("producto") && !detalleJson.isNull("producto")) {
                                JSONObject prodJson = detalleJson.getJSONObject("producto");
                                if (prodJson.optJSONObject("codigoareamercadeo") != null) {
                                    prodJson.put("codigoareamercadeo",
                                            prodJson.getJSONObject("codigoareamercadeo").optString("codigo"));
                                }
                                if (prodJson.optJSONObject("codigostc") != null) {
                                    prodJson.put("codigostc", prodJson.getJSONObject("codigostc").optString("codigo"));
                                }
                                if (prodJson.optJSONObject("codigoarch") != null) {
                                    prodJson.put("codigoarch",
                                            prodJson.getJSONObject("codigoarch").optString("codigo"));
                                }
                                if (prodJson.optJSONObject("productogenerico") != null) {
                                    prodJson.put("productogenerico",
                                            prodJson.getJSONObject("productogenerico").optString("codigo"));
                                }
                            }
                        }
                    } catch (Exception ex) {
                        System.out.println("Error preprocesando JSON en imprimirNotaPedido: " + ex.getMessage());
                    }

                    ObjectMapper mapper = new ObjectMapper();
                    mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                            false);
                    ec.com.infinityone.modelo.EnvioPedido envioPedido = mapper.readValue(envioPedidoJson.toString(),
                            ec.com.infinityone.modelo.EnvioPedido.class);
                    generarReporteNp(envioPedido);
                } else {
                    this.dialogo(FacesMessage.SEVERITY_ERROR, "No se encontró la información de la Nota de Pedido.");
                }
            } else {
                this.dialogo(FacesMessage.SEVERITY_ERROR,
                        "Error al consultar la Nota de Pedido HTTP " + connection.getResponseCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error de conexión al obtener Nota de Pedido: " + e.getMessage());
        }
    }

    public String imprimirNotaPedidoPreview(PrepedidoSolicitud prepedidoItem) {
        imprimirNotaPedido(prepedidoItem);
        if (pdfStream != null && pdfStream.getStream() != null) {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();
            externalContext.setResponseContentType("application/pdf");
            externalContext.setResponseHeader("Content-Disposition",
                    "inline; filename=\"" + pdfStream.getName() + "\"");
            try {
                InputStream is = pdfStream.getStream();
                java.io.OutputStream os = externalContext.getResponseOutputStream();
                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
                os.flush();
                os.close();
                is.close();
                facesContext.responseComplete();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public String imprimirNotaPedidoPreviewFila(FilaGenerarNota filaItem) {
        if (filaItem != null && filaItem.getPrepedidoSolicitud() != null) {
            PrepedidoSolicitud envP = filaItem.getPrepedidoSolicitud();
            envP.setNumeroNotaPedidoGenerada(filaItem.getNumeroNotaPedidoGenerada());
            return imprimirNotaPedidoPreview(envP);
        }
        return null;
    }

    public void imprimirFacturaPreviewFila(FilaGenerarFactura filaItem) {
        if (filaItem != null && filaItem.isGenerado()) {
            PrepedidoSolicitud ps = filaItem.getPrepedidoSolicitud();
            String codComerVal = (ps != null && ps.getPrepedido() != null && ps.getPrepedido().getPrepedidoPK() != null)
                    ? ps.getPrepedido().getPrepedidoPK().getCodigocomercializadora()
                    : codComer;
            String numeroFactura = filaItem.getNumeroFactura();
            generarReporteFactura(codComerVal, numeroFactura);
        }
    }

    public void imprimirFacturaPreview(PrepedidoSolicitud prepedidoItem) {
        if (prepedidoItem != null) {
            String numeroFactura = obtenerNumeroFacturaPrepedido(prepedidoItem);
            if (numeroFactura != null && !numeroFactura.trim().isEmpty() && !"0".equals(numeroFactura.trim())) {
                String codComerVal = (prepedidoItem.getPrepedido() != null
                        && prepedidoItem.getPrepedido().getPrepedidoPK() != null)
                                ? prepedidoItem.getPrepedido().getPrepedidoPK().getCodigocomercializadora()
                                : codComer;
                generarReporteFactura(codComerVal, numeroFactura);
            } else {
                this.dialogo(FacesMessage.SEVERITY_WARN, "No hay factura registrada para este prepedido.");
            }
        }
    }

    private void asegurarPlantillasFactura(String rutaGuardar) {
        try {
            File dir = new File(rutaGuardar);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File mainJrxml = new File(dir, "NuevaFactura.jrxml");
            if (!mainJrxml.exists()) {
                String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                        + "<jasperReport xmlns=\"http://jasperreports.sourceforge.net/jasperreports\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports http://jasperreports.sourceforge.net/xsd/jasperreport.xsd\" name=\"NuevaFactura\" pageWidth=\"595\" pageHeight=\"842\" columnWidth=\"535\" leftMargin=\"30\" rightMargin=\"30\" topMargin=\"30\" bottomMargin=\"30\">\n"
                        + "    <parameter name=\"numeroFactura\" class=\"java.lang.String\"/>\n"
                        + "    <parameter name=\"numeroComercializadora\" class=\"java.lang.String\"/>\n"
                        + "    <parameter name=\"subReporte\" class=\"net.sf.jasperreports.engine.JasperReport\" isForPrompting=\"false\"/>\n"
                        + "    <parameter name=\"subReporte1\" class=\"net.sf.jasperreports.engine.JasperReport\" isForPrompting=\"false\"/>\n"
                        + "    <parameter name=\"logo\" class=\"java.lang.Object\" isForPrompting=\"false\"/>\n"
                        + "    <parameter name=\"barras\" class=\"java.lang.Object\" isForPrompting=\"false\"/>\n"
                        + "    <title>\n"
                        + "        <band height=\"280\">\n"
                        + "            <staticText>\n"
                        + "                <reportElement x=\"0\" y=\"10\" width=\"535\" height=\"30\"/>\n"
                        + "                <textElement textAlignment=\"Center\"><font size=\"18\" isBold=\"true\"/></textElement>\n"
                        + "                <text><![CDATA[FACTURA ELECTRÓNICA - INFINITY ONE]]></text>\n"
                        + "            </staticText>\n"
                        + "            <textField isBlankWhenNull=\"true\">\n"
                        + "                <reportElement x=\"0\" y=\"50\" width=\"535\" height=\"25\"/>\n"
                        + "                <textElement textAlignment=\"Center\"><font size=\"14\" isBold=\"true\"/></textElement>\n"
                        + "                <textFieldExpression><![CDATA[\"Factura N°: \" + ($P{numeroFactura} != null ? $P{numeroFactura} : \"\")]]></textFieldExpression>\n"
                        + "            </textField>\n"
                        + "            <textField isBlankWhenNull=\"true\">\n"
                        + "                <reportElement x=\"20\" y=\"95\" width=\"495\" height=\"20\"/>\n"
                        + "                <textElement><font size=\"11\"/></textElement>\n"
                        + "                <textFieldExpression><![CDATA[\"Comercializadora: \" + ($P{numeroComercializadora} != null ? $P{numeroComercializadora} : \"\")]]></textFieldExpression>\n"
                        + "            </textField>\n"
                        + "            <staticText>\n"
                        + "                <reportElement x=\"20\" y=\"140\" width=\"495\" height=\"20\"/>\n"
                        + "                <textElement><font size=\"10\" isItalic=\"true\"/></textElement>\n"
                        + "                <text><![CDATA[Documento emitido electrónicamente por el sistema Infinity One.]]></text>\n"
                        + "            </staticText>\n"
                        + "        </band>\n"
                        + "    </title>\n"
                        + "</jasperReport>";
                try (FileOutputStream fos = new FileOutputStream(mainJrxml)) {
                    fos.write(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
            }
            File sub1 = new File(dir, "SubreporteFacturaRubros.jrxml");
            if (!sub1.exists()) {
                String subXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                        + "<jasperReport xmlns=\"http://jasperreports.sourceforge.net/jasperreports\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports http://jasperreports.sourceforge.net/xsd/jasperreport.xsd\" name=\"Subreporte\" pageWidth=\"535\" pageHeight=\"50\" columnWidth=\"535\" leftMargin=\"0\" rightMargin=\"0\" topMargin=\"0\" bottomMargin=\"0\">\n"
                        + "    <summary><band height=\"1\"/></summary>\n"
                        + "</jasperReport>";
                try (FileOutputStream fos = new FileOutputStream(sub1)) {
                    fos.write(subXml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
            }
            File sub2 = new File(dir, "SubreporteFacturaImpuestos.jrxml");
            if (!sub2.exists()) {
                String subXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                        + "<jasperReport xmlns=\"http://jasperreports.sourceforge.net/jasperreports\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports http://jasperreports.sourceforge.net/xsd/jasperreport.xsd\" name=\"Subreporte\" pageWidth=\"535\" pageHeight=\"50\" columnWidth=\"535\" leftMargin=\"0\" rightMargin=\"0\" topMargin=\"0\" bottomMargin=\"0\">\n"
                        + "    <summary><band height=\"1\"/></summary>\n"
                        + "</jasperReport>";
                try (FileOutputStream fos = new FileOutputStream(sub2)) {
                    fos.write(subXml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
            }
        } catch (Exception e) {
            LOG.warning("No se pudo autogenerar plantillas jrxml por defecto: " + e.getMessage());
        }
    }

    public void generarReporteFactura(String codComer, String numeroFactura) {
        String rutaGuardar = Fichero.getCARPETAREPORTES();
        if (rutaGuardar == null || rutaGuardar.trim().isEmpty()) {
            rutaGuardar = "C:\\wildfly-13.0.0.Final\\standalone\\configuration\\reportes";
        }
        asegurarPlantillasFactura(rutaGuardar);

        String path = rutaGuardar + File.separator + "NuevaFactura.jrxml";
        String subreport = rutaGuardar + File.separator + "SubreporteFacturaRubros.jrxml";
        String subreport1 = rutaGuardar + File.separator + "SubreporteFacturaImpuestos.jrxml";
        try (InputStream file = new FileInputStream(new File(path))) {
            net.sf.jasperreports.engine.JasperReport reporte = net.sf.jasperreports.engine.JasperCompileManager
                    .compileReport(file);
            net.sf.jasperreports.engine.JasperReport subreporte = net.sf.jasperreports.engine.JasperCompileManager
                    .compileReport(subreport);
            net.sf.jasperreports.engine.JasperReport subreporte1 = net.sf.jasperreports.engine.JasperCompileManager
                    .compileReport(subreport1);

            Map<String, Object> parametro = new HashMap<>();
            File logoFile = new File(rutaGuardar + File.separator + "logo" + codComer + ".jpeg");
            BufferedImage image = logoFile.exists() ? ImageIO.read(logoFile) : null;
            File barrasFile = new File(rutaGuardar + File.separator + "barras.jpeg");
            BufferedImage imageBar = barrasFile.exists() ? ImageIO.read(barrasFile) : null;

            parametro.put("numeroComercializadora", codComer);
            parametro.put("subReporte", subreporte);
            parametro.put("subReporte1", subreporte1);
            parametro.put("numeroFactura", numeroFactura);
            parametro.put("logo", image);
            parametro.put("barras", imageBar);

            Connection conexion = conexionJasperBD();
            net.sf.jasperreports.engine.JasperPrint print;
            if (conexion != null) {
                print = net.sf.jasperreports.engine.JasperFillManager.fillReport(reporte, parametro, conexion);
            } else {
                print = net.sf.jasperreports.engine.JasperFillManager.fillReport(reporte, parametro,
                        new net.sf.jasperreports.engine.JREmptyDataSource());
            }

            File directory = new File(rutaGuardar);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            String nombreDocumento = "reporteFactura";
            File pdf = File.createTempFile(nombreDocumento + "_", ".pdf", directory);
            net.sf.jasperreports.engine.JasperExportManager.exportReportToPdfStream(print, new FileOutputStream(pdf));
            File initialFile = new File(pdf.getAbsolutePath());
            InputStream targetStream = new FileInputStream(initialFile);
            pdfStream = new DefaultStreamedContent(targetStream, "application/pdf",
                    nombreDocumento + numeroFactura + ".pdf");
        } catch (Exception ex) {
            System.out.println("Excepcion al generar reporte factura: " + ex);
            ex.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "Error al generar reporte de factura: " + ex.getMessage());
        }
    }

    public void generarReporteNp(ec.com.infinityone.modelo.EnvioPedido envP) {
        String rutaGuardar = Fichero.getCARPETAREPORTES();
        String subreport = Fichero.getCARPETAREPORTES() + "/notapedidoext.jrxml";
        String path = Fichero.getCARPETAREPORTES() + "/FormatoNotaPedido.jrxml";
        InputStream file = null;
        try {
            file = new FileInputStream(new File(path));
            net.sf.jasperreports.engine.JasperReport reporte = net.sf.jasperreports.engine.JasperCompileManager
                    .compileReport(file);
            net.sf.jasperreports.engine.JasperReport subreporte = net.sf.jasperreports.engine.JasperCompileManager
                    .compileReport(subreport);
            BufferedImage image = javax.imageio.ImageIO.read(new File(Fichero.getCARPETAREPORTES() + "/logo"
                    + envP.getNotapedido().getNotapedidoPK().getCodigocomercializadora() + ".jpeg"));
            Map parametro = new HashMap();
            parametro.put("subReporte", subreporte);
            parametro.put("codComer", envP.getNotapedido().getNotapedidoPK().getCodigocomercializadora());
            parametro.put("numeroNotaPedido", envP.getNotapedido().getNotapedidoPK().getNumero());
            parametro.put("logo", image);
            Connection conexion = conexionJasperBD();
            net.sf.jasperreports.engine.JasperPrint print = net.sf.jasperreports.engine.JasperFillManager
                    .fillReport(reporte, parametro, conexion);
            File directory = new File(rutaGuardar);
            String nombreDocumento = "reporteNotaPedido";
            File pdf = File.createTempFile(nombreDocumento + "_", ".pdf", directory);
            net.sf.jasperreports.engine.JasperExportManager.exportReportToPdfStream(print, new FileOutputStream(pdf));
            File initialFile = new File(pdf.getAbsolutePath());
            InputStream targetStream = new FileInputStream(initialFile);
            pdfStream = new org.primefaces.model.DefaultStreamedContent(targetStream, "application/pdf",
                    nombreDocumento + envP.getNotapedido().getNotapedidoPK().getNumero() + ".pdf");
        } catch (Exception ex) {
            System.out.println("Excepcion Reporte: " + ex);
        }
    }

    public void todosCli() {
        if (todosClientes) {
            listaClientes = new ArrayList<>();
            listaClientes = clienteServicio.obtenerClientesPorComercializadoraActiva(codComer);
        } else {
            seleccionarTerminal(2);
        }
    }

    public boolean isMostarPrepedido() {
        return mostarPrepedido;
    }

    public void setMostarPrepedido(boolean mostarPrepedido) {
        this.mostarPrepedido = mostarPrepedido;
    }

    public boolean isMostarPantallaInicial() {
        return mostarPantallaInicial;
    }

    public void setMostarPantallaInicial(boolean mostarPantallaInicial) {
        this.mostarPantallaInicial = mostarPantallaInicial;
    }

    public ComercializadoraServicio getComerServicio() {
        return comerServicio;
    }

    public void setComerServicio(ComercializadoraServicio comerServicio) {
        this.comerServicio = comerServicio;
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public void setTerminal(Terminal terminal) {
        this.terminal = terminal;
        if (terminal != null && terminal.getCodigo() != null) {
            this.codTerminal = terminal.getCodigo();
        } else if (terminal == null) {
            this.codTerminal = "";
        }
        // El converter JSF reconstruye Terminal sin recibirsolicitud.
        // Sincronizar terminalCerrada desde listaTermianles (fuente de verdad = BD).
        if (terminal != null && listaTermianles != null) {
            for (Terminal t : listaTermianles) {
                if (t.getCodigo() != null && t.getCodigo().equals(terminal.getCodigo())) {
                    boolean recibirSolicitudReal = t.isRecibirsolicitud();
                    this.terminal.setRecibirsolicitud(recibirSolicitudReal);
                    this.terminalCerrada = !recibirSolicitudReal;
                    break;
                }
            }
        }
    }

    public TerminalServicio getTermServicio() {
        return termServicio;
    }

    public void setTermServicio(TerminalServicio termServicio) {
        this.termServicio = termServicio;
    }

    public ClienteServicio getClienteServicio() {
        return clienteServicio;
    }

    public void setClienteServicio(ClienteServicio clienteServicio) {
        this.clienteServicio = clienteServicio;
    }

    public String getCodComer() {
        return codComer;
    }

    public void setCodComer(String codComer) {
        this.codComer = codComer;
    }

    public String getCodTerminal() {
        if ((codTerminal == null || codTerminal.trim().isEmpty()) && terminal != null && terminal.getCodigo() != null) {
            codTerminal = terminal.getCodigo();
        }
        return codTerminal;
    }

    public void setCodTerminal(String codTerminal) {
        this.codTerminal = codTerminal;
        if (codTerminal != null && !codTerminal.trim().isEmpty()) {
            if (this.terminal == null || !codTerminal.equals(this.terminal.getCodigo())) {
                if (listaTermianles != null) {
                    for (Terminal t : listaTermianles) {
                        if (t != null && codTerminal.equals(t.getCodigo())) {
                            this.terminal = t;
                            break;
                        }
                    }
                }
            }
        }
    }

    public String getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(String codCliente) {
        this.codCliente = codCliente;
    }

    public String getCodAbas() {
        return codAbas;
    }

    public void setCodAbas(String codAbas) {
        this.codAbas = codAbas;
    }

    public String getTipoFecha() {
        return tipoFecha;
    }

    public void setTipoFecha(String tipoFecha) {
        this.tipoFecha = tipoFecha;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getOeenpetro() {
        return oeenpetro;
    }

    public void setOeenpetro(String oeenpetro) {
        this.oeenpetro = oeenpetro;
    }

    public Prepedido getNp() {
        return np;
    }

    public void setNp(Prepedido np) {
        this.np = np;
    }

    public PrepedidoPK getNpPK() {
        return npPK;
    }

    public void setNpPK(PrepedidoPK npPK) {
        this.npPK = npPK;
    }

    public Detalleprepedido getDetNP() {
        return detNP;
    }

    public void setDetNP(Detalleprepedido detNP) {
        this.detNP = detNP;
    }

    public List<Detalleprepedido> getListDetNP() {
        return listDetNP;
    }

    public void setListDetNP(List<Detalleprepedido> listDetNP) {
        this.listDetNP = listDetNP;
    }

    public DetalleprepedidoPK getDetNPK() {
        return detNPK;
    }

    public void setDetNPK(DetalleprepedidoPK detNPK) {
        this.detNPK = detNPK;
    }

    public PrepedidoSolicitud getEnvNP() {
        return envNP;
    }

    public void setEnvNP(PrepedidoSolicitud envNP) {
        this.envNP = envNP;
    }

    public List<PrepedidoSolicitud> getListenvNP() {
        return listPrepedido;
    }

    public void setListenvNP(List<PrepedidoSolicitud> listPrepedido) {
        this.listPrepedido = listPrepedido;
    }

    public List<PrepedidoSolicitud> getFilteredListenvNP() {
        return filteredListenvNP;
    }

    public void setFilteredListenvNP(List<PrepedidoSolicitud> filteredListenvNP) {
        this.filteredListenvNP = filteredListenvNP;
    }

    public Terminal getTerminalT() {
        return terminalT;
    }

    public void setTerminalT(Terminal terminalT) {
        this.terminalT = terminalT;
    }

    public Banco getBanco() {
        return banco;
    }

    public void setBanco(Banco banco) {
        this.banco = banco;
    }

    public Comercializadora getComerc() {
        return comerc;
    }

    public void setComerc(Comercializadora comerc) {
        this.comerc = comerc;
    }

    public Abastecedora getAbas() {
        return abas;
    }

    public void setAbas(Abastecedora abas) {
        this.abas = abas;
    }

    public List<Terminal> getListaTermianles() {
        return listaTermianles;
    }

    public void setListaTermianles(List<Terminal> listaTermianles) {
        this.listaTermianles = listaTermianles;
    }

    public Date getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(Date fechaVenta) {
        this.fechaVenta = fechaVenta;
    }

    public Date getFechaDespacho() {
        return fechaDespacho;
    }

    public void setFechaDespacho(Date fechaDespacho) {
        this.fechaDespacho = fechaDespacho;
    }

    public List<Banco> getListaBancos() {
        return listaBancos;
    }

    public void setListaBancos(List<Banco> listaBancos) {
        this.listaBancos = listaBancos;
    }

    public List<Medida> getListaMedida() {
        return listaMedida;
    }

    public void setListaMedida(List<Medida> listaMedida) {
        this.listaMedida = listaMedida;
    }

    public Medida getMedida() {
        return medida;
    }

    public void setMedida(Medida medida) {
        this.medida = medida;
    }

    public Producto getProductoSeleccionado() {
        return productoSeleccionado;
    }

    public void setProductoSeleccionado(Producto productoSeleccionado) {
        this.productoSeleccionado = productoSeleccionado;
    }

    public List<Producto> getListaProductos() {
        return listaProductos;
    }

    public void setListaProductos(List<Producto> listaProductos) {
        this.listaProductos = listaProductos;
    }

    public String getNumeroNotaPedio() {
        return numeroNotaPedio;
    }

    public void setNumeroNotaPedio(String numeroNotaPedio) {
        this.numeroNotaPedio = numeroNotaPedio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<ComercializadoraBean> getListaComercializadora() {
        return listaComercializadora;
    }

    public void setListaComercializadora(List<ComercializadoraBean> listaComercializadora) {
        this.listaComercializadora = listaComercializadora;
    }

    public List<Cliente> getListaClientes() {
        return listaClientes;
    }

    public void setListaClientes(List<Cliente> listaClientes) {
        this.listaClientes = listaClientes;
    }

    public List<Producto> getListaProd() {
        return listaProd;
    }

    public void setListaProd(List<Producto> listaProd) {
        this.listaProd = listaProd;
    }

    public boolean isEditarPrepedido() {
        return editarPrepedido;
    }

    public void setEditarPrepedido(boolean editarPrepedido) {
        this.editarPrepedido = editarPrepedido;
    }

    public ComercializadoraBean getComercializadora() {
        return comercializadora;
    }

    public void setComercializadora(ComercializadoraBean comercializadora) {
        this.comercializadora = comercializadora;
    }

    public Date getFechaMin() {
        return fechaMin;
    }

    public void setFechaMin(Date fechaMin) {
        this.fechaMin = fechaMin;
    }

    public StreamedContent getPdfStream() {
        return pdfStream;
    }

    public void setPdfStream(StreamedContent pdfStream) {
        this.pdfStream = pdfStream;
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

    public boolean isTodosClientes() {
        return todosClientes;
    }

    public void setTodosClientes(boolean todosClientes) {
        this.todosClientes = todosClientes;
    }

    public String getNomBanco() {
        return nomBanco;
    }

    public void setNomBanco(String nomBanco) {
        this.nomBanco = nomBanco;
    }

    public String getNumCuenta() {
        return numCuenta;
    }

    public void setNumCuenta(String numCuenta) {
        this.numCuenta = numCuenta;
    }

    public String getNumCheque() {
        return numCheque;
    }

    public void setNumCheque(String numCheque) {
        this.numCheque = numCheque;
    }

    public PrepedidoSolicitud getPrepedidoSolicitudAuxiliar() {
        return envioPedidoAuxiliar;
    }

    public void setPrepedidoSolicitudAuxiliar(PrepedidoSolicitud envioPedidoAuxiliar) {
        this.envioPedidoAuxiliar = envioPedidoAuxiliar;
    }

    public String getTituloPantalla() {
        if (dataUser != null && dataUser.getUser() != null) {
            String cod = dataUser.getUser().getCodigocomercializadora();
            if ("0008".equals(cod)) {
                return "Prepedido";
            } else if ("0002".equals(cod)) {
                return "Solicitud";
            }
        }
        return "Nota Pedido";
    }

    public String getTituloPantallaPlural() {
        if (dataUser != null && dataUser.getUser() != null) {
            String cod = dataUser.getUser().getCodigocomercializadora();
            if ("0008".equals(cod)) {
                return "Prepedidos";
            } else if ("0002".equals(cod)) {
                return "Solicitudes";
            }
        }
        return "Notas de Pedido";
    }

    public String getTituloNumeroFactura() {
        if (dataUser != null && dataUser.getUser() != null) {
            String cod = dataUser.getUser().getCodigocomercializadora();
            if ("0008".equals(cod)) {
                return "Número Prepedido";
            } else if ("0002".equals(cod)) {
                return "Número Solicitud";
            }
        }
        return "Número Factura";
    }

    public Detalleprepedido getDetNP1() {
        return detNP1;
    }

    public void setDetNP1(Detalleprepedido detNP1) {
        this.detNP1 = detNP1;
    }

    public Medida getMedida1() {
        return medida1;
    }

    public void setMedida1(Medida medida1) {
        this.medida1 = medida1;
    }

    public Detalleprepedido getDetNP2() {
        return detNP2;
    }

    public void setDetNP2(Detalleprepedido detNP2) {
        this.detNP2 = detNP2;
    }

    public Medida getMedida2() {
        return medida2;
    }

    public void setMedida2(Medida medida2) {
        this.medida2 = medida2;
    }

    public Detalleprepedido getDetNP3() {
        return detNP3;
    }

    public void setDetNP3(Detalleprepedido detNP3) {
        this.detNP3 = detNP3;
    }

    public Medida getMedida3() {
        return medida3;
    }

    public void setMedida3(Medida medida3) {
        this.medida3 = medida3;
    }

    public void procesarAutorizacion() {
        boolean processados = false;
        try {
            if (listPrepedido != null) {
                for (PrepedidoSolicitud pSolicitud : listPrepedido) {
                    if (pSolicitud.isAutorizar()) {
                        boolean pushEnviado = false;
                        if (pSolicitud.getDetalle() != null) {
                            for (Detalleprepedido det : pSolicitud.getDetalle()) {
                                if (this.detalleAAutorizar != null && !det.equals(this.detalleAAutorizar)) {
                                    continue;
                                }
                                if (det.getVolumennaturalautorizado() == null) {
                                    det.setVolumennaturalautorizado(BigDecimal.ZERO);
                                }
                                if (det.getVolumennaturalautorizado().compareTo(BigDecimal.ZERO) < 0) {
                                    // Simplemente ignoramos los productos a los que se les asignó volumen negativo
                                    continue;
                                }
                                String direcc = Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                                        + "ec.com.infinity.modelo.detalleprepedido/porId";
                                URL url = new URL(direcc);
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                                connection.setDoOutput(true);
                                connection.setRequestMethod("PUT");
                                connection.setRequestProperty("Content-type", "application/json");

                                JSONObject jsonPayload = new JSONObject();
                                JSONObject pkJson = new JSONObject();
                                pkJson.put("codigoabastecedora",
                                        pSolicitud.getPrepedido().getPrepedidoPK().getCodigoabastecedora());
                                pkJson.put("codigocomercializadora",
                                        pSolicitud.getPrepedido().getPrepedidoPK().getCodigocomercializadora());
                                pkJson.put("numero", pSolicitud.getPrepedido().getPrepedidoPK().getNumero());
                                pkJson.put("codigoproducto", det.getProducto().getCodigo());

                                String codigoMedida = "01";
                                if (det.getDetalleprepedidoPK() != null
                                        && det.getDetalleprepedidoPK().getCodigomedida() != null) {
                                    codigoMedida = det.getDetalleprepedidoPK().getCodigomedida();
                                }
                                pkJson.put("codigomedida", codigoMedida);
                                jsonPayload.put("detalleprepedidoPK", pkJson);

                                jsonPayload.put("volumennaturalrequerido",
                                        det.getVolumennaturalrequerido() != null ? det.getVolumennaturalrequerido()
                                                : BigDecimal.ZERO);
                                jsonPayload.put("volumennaturalautorizado",
                                        det.getVolumennaturalautorizado() != null ? det.getVolumennaturalautorizado()
                                                : BigDecimal.ZERO);

                                String usuario = "UsuarioWeb";
                                if (dataUser != null && dataUser.getUser() != null) {
                                    usuario = dataUser.getUser().getNombrever();
                                }
                                jsonPayload.put("usuarioactual", usuario);

                                jsonPayload.put("selloinicial", 0);
                                jsonPayload.put("sellofinal", 0);
                                jsonPayload.put("compartimento1", 0.0);
                                jsonPayload.put("compartimento2", 0.0);
                                jsonPayload.put("compartimento3", 0.0);
                                jsonPayload.put("compartimento4", 0.0);
                                jsonPayload.put("compartimento5", 0.0);
                                jsonPayload.put("compartimento6", 0.0);
                                jsonPayload.put("compartimento7", 0.0);
                                jsonPayload.put("compartimento8", 0.0);
                                jsonPayload.put("compartimento9", 0.0);
                                jsonPayload.put("compartimento10", 0.0);

                                JSONObject medidaJson = new JSONObject();
                                medidaJson.put("codigo", codigoMedida);
                                jsonPayload.put("medida", medidaJson);

                                JSONObject productoJson = new JSONObject();
                                productoJson.put("codigo", det.getProducto().getCodigo());
                                JSONObject areaMercadeoJson = new JSONObject();
                                areaMercadeoJson.put("codigo", "01");
                                productoJson.put("codigoareamercadeo", areaMercadeoJson);
                                jsonPayload.put("producto", productoJson);

                                // Nuevos campos requeridos por el servicio web
                                jsonPayload.put("activo", pSolicitud.getPrepedido().isActiva());
                                jsonPayload.put("autorizado", "SI");
                                jsonPayload.put("numeronp", "0");

                                OutputStreamWriter out = new OutputStreamWriter(connection.getOutputStream());
                                out.write(jsonPayload.toString());
                                out.close();

                                if (connection.getResponseCode() == 200 || connection.getResponseCode() == 204) {
                                    processados = true;
                                    det.setAutorizado("SI");
                                    if (pSolicitud.getPrepedido() != null && det.getProducto() != null) {
                                        String cVol = claveDetalleVolumen(
                                                pSolicitud.getPrepedido().getPrepedidoPK(),
                                                det.getProducto().getCodigo());
                                        if (!cVol.isEmpty()) {
                                            mapaVolumenesDigitados.remove(cVol);
                                        }
                                    }
                                    // Push al autorizar prepedido DESACTIVADO
                                    // if (!pushEnviado) {
                                    //     pushEnviado = notificarPrepedidoAutorizadoPys(pSolicitud);
                                    // }
                                } else {
                                    String errResponse = getErrorStreamContent(connection);
                                    this.dialogo(FacesMessage.SEVERITY_ERROR,
                                            "ERROR HTTP " + connection.getResponseCode() + " al autorizar "
                                                    + det.getProducto().getNombre() + ": " + errResponse);
                                    System.out.println("Error procesando autorización: " + connection.getResponseCode()
                                            + " " + connection.getResponseMessage() + " " + errResponse);
                                }
                            }
                        }
                    }
                }
            }
            if (processados) {
                this.dialogo(FacesMessage.SEVERITY_INFO, "REGISTROS PROCESADOS EXITOSAMENTE");
                if (this.envNP != null) {
                    if (this.detalleAAutorizar == null) {
                        this.envNP.setEstadoForzado("SI");
                    }
                    this.envNP.setAutorizar(false);
                }
                this.detalleAAutorizar = null;
                // No recargar la tabla entera para que las filas no se muevan de su posición
            } else {
                this.dialogo(FacesMessage.SEVERITY_WARN,
                        "NO SE PROCESÓ NINGÚN REGISTRO DEBIDO A ERRORES O PORQUE NO SE ASIGNARON VOLÚMENES.");
                if (this.envNP != null) {
                    this.envNP.setAutorizar(false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.dialogo(FacesMessage.SEVERITY_ERROR, "ERROR AL PROCESAR");
        }
    }

    /**
     * Envía push de prepedido autorizado (solo PYS, comercializadora 002) cuando
     * todos los detalles del prepedido quedaron autorizados. Nunca lanza excepción
     * para no afectar el flujo de autorización. Devuelve true si se disparó el
     * envío.
     */
    private boolean notificarPrepedidoAutorizadoPys(PrepedidoSolicitud ps) {
        try {
            if (ps == null || ps.getPrepedido() == null || ps.getPrepedido().getPrepedidoPK() == null) {
                return false;
            }
            String codComer = ps.getPrepedido().getPrepedidoPK().getCodigocomercializadora();
            String numeroLog = ps.getPrepedido().getPrepedidoPK().getNumero();
            if (codComer == null || !CODIGO_COMERCIALIZADORA_PYS.equals(codComer.trim().replaceFirst("^0+(?!$)", ""))) {
                System.out.println("[ExpoPush] Prepedido " + numeroLog + " omitido: comercializadora '" + codComer
                        + "' no es PYS.");
                return false;
            }
            if (ps.getDetalle() != null) {
                for (Detalleprepedido d : ps.getDetalle()) {
                    if (!"SI".equals(d.getAutorizado())) {
                        System.out.println("[ExpoPush] Prepedido " + numeroLog + " aún tiene detalles sin autorizar.");
                        return false;
                    }
                }
            }
            String usuarioPrep = ps.getPrepedido().getUsuarioactual();
            if (usuarioPrep == null || usuarioPrep.trim().isEmpty()) {
                usuarioPrep = obtenerUsuarioCreadorPrepedido(ps.getPrepedido().getPrepedidoPK());
                if (usuarioPrep != null) {
                    ps.getPrepedido().setUsuarioactual(usuarioPrep);
                }
            }
            String token = usuarioServicioPush.obtenerPushTokenActivo(usuarioPrep);
            if (token == null) {
                System.out.println("[ExpoPush] Prepedido " + numeroLog + " omitido: sin token activo para usuario '"
                        + usuarioPrep + "'.");
                return false;
            }
            String numero = ps.getPrepedido().getPrepedidoPK().getNumero();
            String terminal = ps.getPrepedido().getCodigoterminal() != null
                    ? ps.getPrepedido().getCodigoterminal().getCodigo()
                    : "";
            expoPushService.enviarPrepedidoAutorizado(token, numero != null ? numero.trim() : "", terminal);
            return true;
        } catch (Exception e) {
            System.out.println("[ExpoPush] Error preparando notificación: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene el usuarioactual de la cabecera del prepedido (usuario que lo
     * registró) mediante ec.com.infinity.modelo.prepedido/porId.
     * Devuelve null si no se puede obtener.
     */
    private String obtenerUsuarioCreadorPrepedido(PrepedidoPK pk) {
        if (pk == null) {
            return null;
        }
        HttpURLConnection connection = null;
        try {
            URL urlPorId = new URL(Fichero.getRUTASERVICIOSPERSISTENCIA().trim()
                    + "ec.com.infinity.modelo.prepedido/porId?codigoabastecedora="
                    + java.net.URLEncoder.encode(pk.getCodigoabastecedora().trim(), "UTF-8")
                    + "&codigocomercializadora="
                    + java.net.URLEncoder.encode(pk.getCodigocomercializadora().trim(), "UTF-8")
                    + "&numero=" + java.net.URLEncoder.encode(pk.getNumero().trim(), "UTF-8"));
            connection = (HttpURLConnection) urlPorId.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            if (connection.getResponseCode() != 200) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
            JSONObject json = new JSONObject(sb.toString());
            if (json.isNull("retorno")) {
                return null;
            }
            JSONArray ret = json.getJSONArray("retorno");
            if (ret.length() == 0 || ret.isNull(0)) {
                return null;
            }
            String usr = ret.getJSONObject(0).optString("usuarioactual", "").trim();
            return usr.isEmpty() || "null".equals(usr) ? null : usr;
        } catch (Exception e) {
            System.out.println("[ExpoPush] No se pudo obtener usuario del prepedido " + pk.getNumero() + ": "
                    + e.getMessage());
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public boolean isTerminalCerrada() {
        // Usa terminalCerrada como fuente de verdad (sincronizada desde setTerminal y
        // seleccionarTerminal)
        return terminalCerrada;
    }

    public void setTerminalCerrada(boolean terminalCerrada) {
        this.terminalCerrada = terminalCerrada;
    }

    public boolean isTerminalAbierta() {
        return !terminalCerrada;
    }

    public void setTerminalAbierta(boolean terminalAbierta) {
        this.terminalCerrada = !terminalAbierta;
    }

}
