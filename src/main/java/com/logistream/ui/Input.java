package com.logistream.ui;

import java.util.Scanner;

public class Input {
    private final Scanner scanner;
    public Input(Scanner scanner){this.scanner=scanner;}
    public String text(String prompt){System.out.print(prompt);return scanner.nextLine().trim();}
    public int integer(String prompt){while(true){try{return Integer.parseInt(text(prompt));}catch(NumberFormatException e){System.out.println("Enter a valid whole number.");}}}
    public long longValue(String prompt){while(true){try{return Long.parseLong(text(prompt));}catch(NumberFormatException e){System.out.println("Enter a valid ID.");}}}
    public double decimal(String prompt){while(true){try{return Double.parseDouble(text(prompt));}catch(NumberFormatException e){System.out.println("Enter a valid number.");}}}
    public <E extends Enum<E>> E choice(String prompt,Class<E> type){while(true){try{return Enum.valueOf(type,text(prompt).toUpperCase());}catch(IllegalArgumentException e){System.out.println("Choose one of: "+String.join(", ",java.util.Arrays.stream(type.getEnumConstants()).map(Enum::name).toList()));}}}
}
