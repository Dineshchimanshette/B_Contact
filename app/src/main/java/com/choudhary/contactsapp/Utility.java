package com.choudhary.contactsapp;

import java.util.ArrayList;

public class Utility {

    public  static ArrayList<Model>  contacs = new ArrayList<>();

    public static ArrayList<Model> getContacs() {
        contacs.add(new Model("Abhijeet Wagh","9096047148"));
        contacs.add(new Model("Kapil Sontakke","9518546238"));
        contacs.add(new Model("Dinesh CHIMANSHETTE","9405941552"));
        contacs.add(new Model("GP Shide sir","9975349375"));


       




        return contacs;
    }


}
