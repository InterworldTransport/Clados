/**
 * Geometry and Clifford-algebra structures for representing multivectors and
 * maps of multivectors.
 *
 * <p>An {@link Algebra} defines the geometry available to its elements. Its
 * {@link Basis} contains the {@link Blade} elements generated from
 * {@link Generator} directions, and its {@link GProduct} records how basis
 * blades multiply for the chosen signature. The algebra also carries a
 * {@link Foot} reference identifying a tangent 'point' from which that geometry
 * is interpreted if curvature is considered. A foot is a just reference label.
 *
 * <p>A {@link Monad} is CladosG's multivector: a linear combination of blades
 * in one algebra. Its coefficients are held by a {@link Scale}, which pairs
 * blade weights with the basis and uses numeric types from
 * {@code org.interworldtransport.cladosF}. Those coefficient types extend
 * {@link org.interworldtransport.cladosF.ProtoN} and implement
 * {@link org.interworldtransport.cladosF.Field} and
 * {@link org.interworldtransport.cladosF.Normalizable}; available real and
 * complex precisions include {@link org.interworldtransport.cladosF.RealF},
 * {@link org.interworldtransport.cladosF.RealD},
 * {@link org.interworldtransport.cladosF.ComplexF}, and
 * {@link org.interworldtransport.cladosF.ComplexD}.
 *
 * <p>A {@link Nyad} groups monads that share a foot, while allowing them to
 * belong to different algebras. Depending on their algebra relationships, a
 * nyad can represent a collection or support composition of transformations.
 * For an explicit blade-to-blade linear map between algebras, see
 * {@link Connection}.
 *
 * <p>Use this package with {@code cladosF} for coefficient arithmetic and
 * {@code cladosG} for the geometric frame, basis, products, and multivectors.
 * 
 * <p>The {@link GCache} keeps a list of {@link Basis} and {@link GProduct} 
 * objects that are to be shared by reference. The cache is maintained through 
 * simple list handling methods. In usage scenarios involving large numbers of
 * generators, these two objects can become quite large making re-use necessary 
 * for systems with modest amounts of RAM.
 * 
 * <p>Finding a {@link Basis} is done by offering the ordinal of the largest 
 * {@link Generator} used to buid it as follows:
 * 
 * <pre>{@code
 * byte max = 4;
 * Optional<Basis> isItCached = GCache.findBasis((byte) max);
 * if (isItCached.isPresent()) {
 *  //Do something with isItCached.get() as the Basis and skip creating a new one
 * }
 * }</pre>
 * 
 * <p>Finding a {@link GProduct} in the cache is similar except one offers the
 * possibly matching product signature as a string.
 *  
 * <p>The {@link GBuilder} is a static enumeration with one instance that provides
 * factory services for the other classes in the package. These methods enable one 
 * to bypass most constructors for commonly performed operations. 
 * 
 * <p>For example, it is not uncommon to need the pscalar in the algebra associated
 * to a particular monad. Building it by hand is tedious and risk breaking it in a 
 * way that would cause reference match tests to fail. Using the factory looks like:
 * 
 * <pre>{@code
 * Monad pscalar4Diameter = GBuilder.pscalarOfMonad(diameter);
 * }</pre>
 * 
 * <p> {@link GBuilder} has many other methods for creating and copying other objects
 * in this package, but it is also where the validation methods are kept. For example,
 * if an offered signature string looks like "+++o-" instead of "+++0-" the validator
 * will report FALSE thus permit the calling object to throw an exception or fix it.
 * 
 * <p>The interfaces {@link Modal} and {@link Unitized} enforce certain contracts expected
 * of the weights of Blades in a multivector. They allow for the 
 * {@link org.interworldtransport.cladosF.ProtoN} child classes to be referred to by 
 * their common traits instead of their precise types. 
 * 
 * <p>For example, where weights are expected to represent physical units, they should
 * have a {@link org.interworldtransport.cladosF.Cardinal} and getting it should never
 * return a null pointer no matter which ProtoN child is used. The {@link Modal} interface 
 * is similar in that it enforces a non-null response to getting an object's numeric mode
 * represented as one of the CladosField enumerated elements.
 * 
 * @see Algebra
 * @see Monad
 * @see Nyad
 */
package org.interworldtransport.cladosG;