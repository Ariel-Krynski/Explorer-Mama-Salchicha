
package markov;

import arboles.ABB;
import estructuras.Lista;
import estructuras.ListaEnlazada;

import java.util.Random;

public class ModeloMarkov {

    private static class Transicion implements Comparable<Transicion> {

        String estado;
        Lista<Character> sig = new ListaEnlazada<Character>();

        Transicion(String e) {
            estado = e;
        }

        @Override
        public int compareTo(Transicion o) {
            return estado.compareTo(o.estado);
        }
    }

    private ABB<Transicion> tabla = new ABB<Transicion>();

    private String corpus = "";
    private int orden = 1;

    private final Random azar = new Random();

    // =========================================
    // ENTRENAMIENTO DEL MODELO
    // =========================================

    public void entrenar(String texto, int k) {

        if (texto == null) {
            texto = "";
        }

        if (k < 1 || k > 4) {
            throw new IllegalArgumentException(
                    "El orden debe estar entre 1 y 4"
            );
        }

        corpus = texto;
        orden = k;

        tabla = new ABB<Transicion>();

        // Guarda contextos de longitud 1 hasta K.
        // Esto permite realizar retrocesos cuando
        // un contexto no tiene sucesores.

        for (int i = 0; i < texto.length(); i++) {

            for (int largo = 1;
                 largo <= k && i + largo < texto.length();
                 largo++) {

                String estado = texto.substring(i, i + largo);

                Transicion t = buscar(estado);

                if (t == null) {
                    t = new Transicion(estado);
                    tabla.insertar(t);
                }

                t.sig.agregar(texto.charAt(i + largo));
            }
        }
    }

    // =========================================
    // BUSQUEDA DE CONTEXTOS
    // =========================================

    private Transicion buscar(String estado) {

        return tabla.obtener(new Transicion(estado));
    }

    // =========================================
    // SELECCION DE CONTEXTO INICIAL
    // =========================================

    private String contextoInicial() {

        // El contexto debe tener al menos un
        // caracter posterior dentro del corpus.

        int largo = Math.min(orden, corpus.length() - 1);

        int inicio = azar.nextInt(corpus.length() - largo);

        return corpus.substring(inicio, inicio + largo);
    }

    // =========================================
    // GENERACION DE TEXTO
    // =========================================

    public String generar(int max) {

        if (corpus.trim().isEmpty()) {
            return "La mazmorra permanece en silencio.";
        }

        if (corpus.length() < 2) {
            return corpus;
        }

        if (max <= 0) {
            return "";
        }

        // Selecciona un contexto inicial válido.
        String estado = contextoInicial();

        StringBuilder salida = new StringBuilder(estado);

        boolean huboRetroceso = false;
        boolean huboReinicio = false;

        for (int i = 0; i < max; i++) {

            Transicion t = buscar(estado);

            // ---------------------------------
            // RETROCESO DE CONTEXTO
            // ---------------------------------

            // Si no hay sucesores, reduce el contexto
            // eliminando el primer caracter.

            while ((t == null || t.sig.estaVacia())
                    && estado.length() > 1) {

                estado = estado.substring(1);

                huboRetroceso = true;

                t = buscar(estado);
            }

            // ---------------------------------
            // REINICIO DEL CONTEXTO
            // ---------------------------------

            // Si tampoco existen sucesores con el
            // contexto más pequeño, selecciona
            // un nuevo contexto del corpus.

            if (t == null || t.sig.estaVacia()) {

                estado = contextoInicial();

                huboReinicio = true;

                // Busca los sucesores del nuevo contexto.
                t = buscar(estado);
            }

            // Si por alguna razón no encuentra una
            // transición válida, finaliza la generación.

            if (t == null || t.sig.estaVacia()) {
                break;
            }

            // ---------------------------------
            // SELECCION DEL SIGUIENTE CARACTER
            // ---------------------------------

            // Selecciona aleatoriamente uno de los
            // posibles caracteres sucesores.

            char c = t.sig.obtener(
                    azar.nextInt(t.sig.tamanio())
            );

            salida.append(c);

            // ---------------------------------
            // ACTUALIZACION DEL CONTEXTO
            // ---------------------------------

            estado = estado + c;

            // Conserva como máximo K caracteres.

            if (estado.length() > orden) {

                estado = estado.substring(
                        estado.length() - orden
                );
            }
        }

        // ---------------------------------
        // RESULTADO FINAL
        // ---------------------------------

        String resultado = salida.toString();

        if (resultado.trim().isEmpty()) {
            resultado = "Ecos antiguos recorren la sala.";
        }

        // ---------------------------------
        // AVISOS DEL MODELO DE MARKOV
        // ---------------------------------

        if (huboRetroceso || huboReinicio) {

            resultado += "\n[Aviso Markov: ";

            if (huboRetroceso) {
                resultado += "se redujo el contexto";
            }

            if (huboRetroceso && huboReinicio) {
                resultado += " y ";
            }

            if (huboReinicio) {
                resultado += "se reinicio desde el corpus";
            }

            resultado += "]";
        }

        return resultado;
    }

    // =========================================
    // METODOS DE CONSULTA
    // =========================================

    public int getOrden() {
        return orden;
    }

    public int cantidadEstados() {
        return tabla.tamanio();
    }
}
