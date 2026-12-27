import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.text.DecimalFormat;

/**
 * @author Nerea
 * @version 1.0
 * Clase AnalizadorInventarioSAX para leer el documento XML de componentes,
 * mostrar el informe detallado por pantalla y calcular el resumen global.
 */

public class AnalizadorInventarioSAX {

    /**
     * Metodo principal para poder lanzar el programa
     */

    static void main() {

        //Ruta del XML "componentes.xml"
        String rutaArchivo = "componentes.xml";
        File archivo = new File(rutaArchivo);

        //Comprobamos que el fichero existe y que es un fichero valido (no una carpeta)
        if (!archivo.exists() || !archivo.isFile()) {
            System.err.println("Error: No se ha encontrado el archivo XML en: " + rutaArchivo);
            System.exit(1);
        }

        try {
            //Fabrica que crea el lector SAX segun la configuracion deseada
            SAXParserFactory factory = SAXParserFactory.newInstance();
            //Instancia el parser SAX configurado
            SAXParser saxParser = factory.newSAXParser();

            //Manejador con los metodos que reaccionan a los eventos del XML
            InventarioHandler handler = new InventarioHandler();
            saxParser.parse(archivo, handler);
        } catch (Exception e) {
            System.err.println("Error al procesar el documento XML: " + e.getMessage());
        }
    }

    /**
     * Manejador de eventos SAX que hereda de DefaultHandler para sobrescribir
     * solo los metodos que nos interesan durante la lectura secuencial.
     */

    private static class InventarioHandler extends DefaultHandler {

        //Acumula el texto de la etiqueta actual (SAX puede partirlo en varias llamadas)
        private final StringBuilder contenidoElemento = new StringBuilder();

        //Datos del componente que se esta leyendo en este momento
        private String idActual;
        private String nombreActual;
        private String fabricanteActual;
        private double precioActual;
        private int cantidadActual;

        //Acumuladores globales para el resumen final
        private int totalUnidades = 0;
        private double valorTotalInventario = 0.0;
        private boolean hayComponentesPrevios = false;

        //Formateadores numericos para mostrar 2 decimales y separadores de miles
        private final DecimalFormat formatoDecimal;
        private final DecimalFormat formatoMoneda;

        public InventarioHandler() {
            this.formatoDecimal = new DecimalFormat("0.00");
            this.formatoMoneda = new DecimalFormat("#,##0.00");
        }

        @Override
        public void startDocument() {
            //Se ejecuta una sola vez al empezar a leer el XML
            System.out.println("=== INFORME DE VALORACIÓN DE INVENTARIO ===");
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            //Limpiamos el buffer antes de leer el contenido de la nueva etiqueta
            contenidoElemento.setLength(0);

            //Al abrir <componente>, recuperamos su atributo id y reiniciamos campos
            if ("componente".equals(qName)) {
                idActual = attributes.getValue("id");
                nombreActual = null;
                fabricanteActual = null;
                precioActual = 0.0;
                cantidadActual = 0;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            //Añade el fragmento de texto leido dentro de la etiqueta activa
            contenidoElemento.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String texto = contenidoElemento.toString();

            switch (qName) {
                case "nombre":
                    nombreActual = texto;
                    break;
                case "fabricante":
                    fabricanteActual = texto;
                    break;
                case "precioUnitario":
                    //Convierte el texto XML a double
                    precioActual = Double.parseDouble(texto);
                    break;
                case "cantidad":
                    cantidadActual = Integer.parseInt(texto);
                    break;
                case "componente":
                    //Separador entre componentes
                    if (hayComponentesPrevios) {
                        System.out.println("-------------------------------------------");
                    }
                    hayComponentesPrevios = true;

                    //Calculos del componente y acumulacion en el total global
                    double subtotal = precioActual * cantidadActual;
                    totalUnidades += cantidadActual;
                    valorTotalInventario += subtotal;

                    System.out.println("[Componente " + idActual + "]");
                    System.out.println("- Nombre: " + nombreActual);
                    System.out.println("- Fabricante: " + fabricanteActual);
                    System.out.println("- Precio unitario: " + formatoDecimal.format(precioActual) + " €");
                    System.out.println("- Cantidad: " + cantidadActual + " unidades");
                    System.out.println("- Subtotal: " + formatoDecimal.format(subtotal) + " €");
                    break;
                default:
                    break;
            }
        }

        @Override
        public void endDocument() {
            //Se ejecuta al terminar de leer todo el XML: imprime el resumen global
            System.out.println("-------------------------------------------");
            System.out.println("=== RESUMEN GLOBAL ===");
            System.out.println("- Total de artículos en stock: " + totalUnidades + " unidades");
            System.out.println("- Valor total del inventario: " + formatoMoneda.format(valorTotalInventario) + " €");
        }
    }
}