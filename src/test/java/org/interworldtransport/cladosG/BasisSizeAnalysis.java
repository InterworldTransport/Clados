package org.interworldtransport.cladosG;

//import java.util.EnumSet;

import org.junit.jupiter.api.Test;
import org.openjdk.jol.info.ClassLayout;
//import org.openjdk.jol.info.GraphLayout;



public class BasisSizeAnalysis {
    Basis b0;

    @Test
    void testABasis() {
        b0 = Basis.using((byte) 0);
        //System.out.println("Basis - scalar only");
        //System.out.println(ClassLayout.parseInstance(b0).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.bladeList).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.gradeList).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.keyIndexMap).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.uuid).toPrintable());


        //b0 = Basis.using(Generator.E1);
        //System.out.println("Basis - E1");
        //System.out.println(ClassLayout.parseInstance(b0).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.bladeList).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.gradeList).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.keyIndexMap).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.uuid).toPrintable());

        b0 = Basis.using(Generator.E8);
        System.out.println("Basis - E8");
        System.out.println(ClassLayout.parseInstance(b0).toPrintable());
        System.out.println(ClassLayout.parseInstance(b0.bladeList).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.gradeList).toPrintable());
        //System.out.println(ClassLayout.parseInstance(b0.keyIndexMap).toPrintable());
        System.out.println(ClassLayout.parseInstance(b0.uuid).toPrintable());

    }

}