/**
 * Numeric field values used as coefficients in Clados geometric computations.
 *
 * <p>The scalar types are {@link RealF} and {@link ComplexF}, which store
 * {@code float} components, and {@link RealD} and {@link ComplexD}, which
 * store {@code double} components. These values share the {@link ProtoN}
 * base type. The {@link Field} interface describes their field operations,
 * while {@link Normalizable} exposes modulus and squared-modulus operations.
 *
 * <p>A {@link Cardinal} associates a unit label with a value. Reuse a
 * {@code Cardinal} when creating values intended to share that label:
 *
 * <pre>{@code
 * Cardinal metres = Cardinal.generate("m");
 * RealD diameter = RealD.create(metres, 3.0);
 * }</pre>
 *
 * <p>This example creates a double-precision real value with the label
 * {@code "m"} and reads its numeric component.
 * 
 * <p>The {@link FCache} keeps a list of {@link Cardinal} objects that are
 * to be shared by reference. The cache is maintained through simple list
 * handling methods. If from the example above 'metres' was already cached, 
 * the code could be changed to:
 * 
 * <pre>{@code
 * RealD diameter = RealD.create(FCache.findCardinal("m"), 3.0);
 * }</pre>
 * 
 * <p>The {@link FBuilder} is a static enumeration with each representing the
 * possible descendents of {@link ProtoN}. Each 'value' of the enum provides
 * factory methods tuned to the children classes which currently include 
 * {@link RealF}, {@link ComplexF}, {@link RealD}, and {@link ComplexD}. 
 * These methods enable one to bypass the children constructors, generalize
 * number construction, and avoid common floating point precision errors. 
 * 
 * <p>The example above built RealD distance which could be reused as follows.
 * 
 * <pre>{@code
 * RealD radius = FBuilder.REALD.copyOf(diameter).scale(Double.valueOf(0.5D));
 * }</pre>
 * 
 * <p>The interfaces {@link Field} and {@link Normalizable} enforce certain
 * contracts expected of numbers and allow for the {@link ProtoN} child 
 * classes to be referred to by their common traits instead of their precise
 * types. For example, all the child types are normalizable, but how they are 
 * is a type detail. For another example, all of them can be added, but how 
 * they do it and what limits are imposed is a type detail. Numbers of different
 * floating point precision can be added in theory, but the {@link ProtoN} 
 * children will object.
 */
package org.interworldtransport.cladosF;
