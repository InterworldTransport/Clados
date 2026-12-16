package org.interworldtransport.cladosG;

import java.util.EnumSet;

import org.junit.jupiter.api.Test;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;

/**
 * bitKey is the base-2 representation of the blade's generators.
	private int bitKey = 0;
 * Long integer key representing the blade used mostly for sorting.
 * This key's exp base is the largest generator's ordinal +1 instead of two.
    private long key = 0L;

 * This is the internal representation of the generators involved in the blade.
    private EnumSet<Generator> genSet;
 * Ordinal of the largest generator one might find in the Generator EnumSet.
	protected final byte maxGen; // This should be gradeCount-1 in a related basis
 * Case: +1(-1) => Generator enumset is an even(odd) number of permutations from the natural order. 
	private byte sign = 1;
*/

public class BladeSizeAnalysis {

    EnumSet<Generator> gstar = EnumSet.noneOf(Generator.class);
    Blade a0 = Blade.createScalarBlade(Generator.E1);

    @Test
    void testBlade(){
        a0 = Blade.createBlade((byte) 0);
        System.out.println("0 | "+GraphLayout.parseInstance(a0).totalSize());

        a0 = Blade.createScalarBlade(Generator.E1); //Scalar blade will have an empty enumset.
        
        //System.out.print("0 | "+GraphLayout.parseInstance(a0).totalSize() + " | ");
        //System.out.println(GraphLayout.parseInstance(a0.getGenerators()).totalSize());

        //System.out.println(ClassLayout.parseInstance(a0).toPrintable());
        //System.out.println(ClassLayout.parseInstance(a0.getGenerators()).toPrintable());
        //System.out.println(ClassLayout.parseInstance(a0.get(Generator.E1)).toPrintable());
    

        // *********************************************
        a0= Blade.augmentBlade(a0, Generator.E1);
        a0= Blade.augmentBlade(a0, Generator.E2);
        a0= Blade.augmentBlade(a0, Generator.E3);
        a0= Blade.augmentBlade(a0, Generator.E4);
        a0= Blade.augmentBlade(a0, Generator.E5);
        a0= Blade.augmentBlade(a0, Generator.E6);
        a0= Blade.augmentBlade(a0, Generator.E7);
        a0= Blade.augmentBlade(a0, Generator.E8);

        System.out.print(a0.maxGenerator() +" | "+GraphLayout.parseInstance(a0).totalSize() + " | ");
        System.out.println(GraphLayout.parseInstance(a0.getGenerators()).totalSize());

        System.out.println(ClassLayout.parseInstance(a0).toPrintable());
        System.out.println(ClassLayout.parseInstance(a0.getGenerators()).toPrintable());
        System.out.println(ClassLayout.parseInstance(a0.get(Generator.E2)).toPrintable());

    }
}
