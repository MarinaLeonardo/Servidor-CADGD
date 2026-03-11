/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.marina.godsbattle;

import java.util.ArrayList;
import pojosgd.ExcepcionGD;
import pojosgd.Objeto;
import pojosgd.Personajeobjeto;

/**
 *
 * @author Marina
 */
public class NewMain {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        try {
            CADGD cad = new CADGD();

            System.out.println(cad.leerPiso(2));
            
            ArrayList<Personajeobjeto> lista = cad.leerPersonajeObjetoDeUsuario(2);

            for (Personajeobjeto po : lista) {
                            
                System.out.println(po.toString());
            }
            
            System.out.println(cad.leerPersonajeObjeto(1,2));
            System.out.println(cad.leerEnemigo(1));
            

            ArrayList<Objeto> ob = cad.leerObjetos();
            
            for (Objeto o : ob) {
                            
                System.out.println(o.toString());
            }
            
            
        } catch (ExcepcionGD ex) {
            System.out.println(ex);
        }
    }

}
