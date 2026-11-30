package pe.utp.ferreteria.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import pe.utp.ferreteria.facade.EntradaFacade;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.facade.impl.EntradaFacadeImpl;
import pe.utp.ferreteria.facade.impl.InventarioFacadeImpl;

/**
 * INYECCIÓN DE DEPENDENCIAS con CDI (Contexts and Dependency Injection).
 *
 * Los Managed Beans de JSF y los recursos de la API REST no hacen "new InventarioFacadeImpl()": declaran
 * {@code @Inject InventarioFacade inventario;} y el contenedor (GlassFish) les entrega el objeto que
 * producen estos métodos. Así dependen solo de la INTERFAZ de la Fachada (inversión de dependencias).
 *
 * Las fachadas no guardan estado (sus DAO solo ejecutan SQL), por eso basta UNA instancia para toda la
 * aplicación (@ApplicationScoped). CDI las envuelve en un proxy serializable, lo que permite inyectarlas
 * en beans @ViewScoped y @SessionScoped.
 *
 * Nota: beans.xml usa bean-discovery-mode="annotated"; las clases XxxFacadeImpl no tienen anotaciones de
 * CDI, por eso la única forma de obtenerlas es este productor (no hay ambigüedad).
 */
@ApplicationScoped
public class FachadaProducer {

    @Produces
    @ApplicationScoped
    public InventarioFacade crearInventarioFacade() {
        return new InventarioFacadeImpl();
    }

    @Produces
    @ApplicationScoped
    public EntradaFacade crearEntradaFacade() {
        return new EntradaFacadeImpl();
    }
}
