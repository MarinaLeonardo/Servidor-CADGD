package com.marina.godsbattle;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import pojosgd.Personaje;
import pojosgd.Usuario;

public class HiloCliente extends Thread {

    private Socket socket;

    public HiloCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try (
                ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());) {

            // 1️⃣ Leemos UNA única petición
            Object peticion = ois.readObject();

            // 2️⃣ Diferenciamos por tipo
            if (peticion instanceof PeticionUsuario) {

                manejarUsuario((PeticionUsuario) peticion, oos);

            } else if (peticion instanceof PeticionPersonaje) {

                manejarPersonaje((PeticionPersonaje) peticion, oos);

            } else {

                System.out.println("Petición desconocida recibida.");
            }

        } catch (Exception e) {
            System.out.println("Error en HiloCliente: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (Exception e) {
                System.out.println("Error cerrando socket: " + e.getMessage());
            }
        }
    }

    // ======================================================
    // 🔵 MANEJO DE USUARIOS
    // ======================================================
    private void manejarUsuario(PeticionUsuario peticion, ObjectOutputStream oos) throws Exception {

        CADGD cad = new CADGD();
        RespuestaUsuario respuesta = new RespuestaUsuario();
        boolean exito;

        switch (peticion.getTipoOperacion()) {

            case PING:
                respuesta.setExito(true);
                respuesta.setMensaje("PONG Usuario");
                break;

            case CREATE:
                exito = cad.insertarUsuario(peticion.getUsuario());
                respuesta.setExito(exito);
                respuesta.setMensaje(exito ? "Usuario creado correctamente"
                        : "Error al crear usuario");
                break;

            case READ: //NO LO TENEMOS EN EL CAD
//                Usuario usuario = cad.leerUsuario(peticion.getIdUsuario());
//                if (usuario != null) {
//                    respuesta.setExito(true);
//                    respuesta.setUsuario(usuario);
//                } else {
//                    respuesta.setExito(false);
//                    respuesta.setMensaje("Usuario no encontrado");
//                }
                respuesta.setExito(false);
                respuesta.setMensaje("Operación READ no implementada");
                break;
            case READ_ALL:
                
                ArrayList<Usuario> lista = cad.leerUsuarios();

                if (!lista.isEmpty()) {
                    respuesta.setUsuarios(lista);
                    respuesta.setExito(true);
                    respuesta.setMensaje("Listado recuperado con " + lista.size() + "");

                } else {
                    respuesta.setExito(false);
                    respuesta.setMensaje("La base de datos parece vacia");
                }
                break;

            case UPDATE:
                exito = cad.modificarUsuario(
                        peticion.getUsuario().getUsuarioIdUsuario(),
                        peticion.getUsuario()
                );
                respuesta.setExito(exito);
                respuesta.setMensaje(exito ? "Usuario actualizado"
                        : "Error al actualizar usuario");
                break;

            case DELETE:
                exito = cad.eliminarUsuario(
                        peticion.getUsuario().getUsuarioIdUsuario()
                );
                respuesta.setExito(exito);
                respuesta.setMensaje(exito ? "Usuario eliminado"
                        : "Error al eliminar usuario");
                break;

            default:
                respuesta.setExito(false);
                respuesta.setMensaje("Operación Usuario desconocida");
                break;
        }

        oos.writeObject(respuesta);
        oos.flush();
    }

    // ======================================================
    // 🔴 MANEJO DE PERSONAJES
    // ======================================================
    private void manejarPersonaje(PeticionPersonaje peticion, ObjectOutputStream oos) throws Exception {

        CADGD cad = new CADGD();
        RespuestaPersonaje respuesta = new RespuestaPersonaje();
        boolean exito;

        switch (peticion.getTipoOperacion()) {

            case PING:
                respuesta.setExito(true);
                respuesta.setMensaje("PONG Personaje");
                break;

            case CREATE:
                exito = cad.insertarPersonaje(peticion.getPersonaje());
                respuesta.setExito(exito);
                respuesta.setMensaje(exito ? "Personaje creado correctamente"
                        : "Error al crear personaje");
                break;

            case READ:
                Personaje personaje = cad.leerPersonaje(peticion.getIdPersonaje());
                if (personaje != null) {
                    respuesta.setExito(true);
                    respuesta.setPersonaje(personaje);
                } else {
                    respuesta.setExito(false);
                    respuesta.setMensaje("Personaje no encontrado");
                }
                break;

            case UPDATE:
                exito = cad.modificarPersonaje(
                        peticion.getIdPersonaje(),
                        peticion.getPersonaje()
                );
                respuesta.setExito(exito);
                respuesta.setMensaje(exito ? "Personaje actualizado"
                        : "Error al actualizar personaje");
                break;

            case DELETE:
                exito = cad.eliminarPersonaje(peticion.getIdPersonaje());
                respuesta.setExito(exito);
                respuesta.setMensaje(exito ? "Personaje eliminado"
                        : "Error al eliminar personaje");
                break;

            default:
                respuesta.setExito(false);
                respuesta.setMensaje("Operación Personaje desconocida");
                break;
        }

        oos.writeObject(respuesta);
        oos.flush();
    }
}
