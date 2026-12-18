/*
 * <h2>Copyright</h2> © 2025 Alfred Differ<br>
 * ------------------------------------------------------------------------ <br>
 * ---org.interworldtransport.cladosG.Basis<br>
 * -------------------------------------------------------------------- <br>
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version. 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.<br><br>
 * 
 * Use of this code or executable objects derived from it by the Licensee 
 * states their willingness to accept the terms of the license. <br> <br>
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.<br> <br>
 * 
 * ------------------------------------------------------------------------ <br>
 * ---org.interworldtransport.cladosG.Basis<br>
 * ------------------------------------------------------------------------ <br>
 */
package org.interworldtransport.cladosG;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.interworldtransport.cladosG.CladosConstant.*;

/**
 * All geometry objects within the cladosG package have elements that form a
 * basis to span the vector space related to the algebra. This basis is
 * represented in the algebra as various products of the generators. This class
 * representation uses sets of generators as Blades and a list of Blades. It
 * also maintains a few methods that help manipulate them.
 * <br><br>
 * The gradeCount is tracked using byte integers as it isn't expected that
 * anyone will work with algebras of more than 126 generators any time soon.
 * <br><br>
 * The bladeCount is computed as (1 &lt;&lt; gradeCount - 1) instead of stored.
 * It is reported as an integer though that DOES limit the size of a basis to 31
 * generators. Again, it isn't expected anyone will need more any time soon.
 * <br><br>
 * The bladeList is stored as an ArrayList of Blades that should be no longer
 * than bladeCount. There is nothing to stop it from being longer or shorter,
 * though, so this is a potential source of error. It really SHOULD be
 * immutable once constructed correctly. Same goes for the Blades contained in
 * the ArrayList.
 * <br><br>
 * Each Blade carries a zero-based order rank. The rank orders blades first by
 * grade and then lexicographically by generator ordinal, which allows the Basis
 * to derive both a blade's index and each grade's starting index without a map.
 * <br><br>
 * The data in this class is stored in objects instead of arrays of primitives.
 * This is intentional. Doing so allows a system to lay them out in memory in
 * any way it finds convenient. There IS an overhead associated with this plan,
 * but it is in recognition that virtualization puts distance between an
 * application and the hardware on which it runs.
 * <br><br>
 * It is expected that Basis objects will be cached, though. There is no reason
 * to create copies within running applications. One MAY do so as no singleton
 * enforcement occurs, but every basis of the same number of generators passes
 * the equality test. A convenient cache already exists in the singleton
 * GCache.
 * <br><br>
 * The choice a limit of 15 generators produces a maximum basis size of 32,768.
 * More can be used, but one must change the 'magic numbers' in the
 * CladosConstant class and recompile.
 * <br><br>
 * There IS a sort buried in the constructor for a Basis. After Blades are
 * generated using the private powerSet method, they are sorted by their order
 * ranks. This preserves contiguous grades while making each rank equal to the
 * blade's zero-based position in the completed Basis.
 * <br><br>
 * This class probably should be implemented as a Java enumeration. It might be
 * some day. The problem with that is construction time scales as O(N^2).
 * Pre-construction of small basis objects makes good sense, but larger ones
 * become problematic especially for users who never intend to use them. If
 * one's primary interest involves Euclidian 3-space, what need is there of a
 * basis with 14 geometric directions and 16384 linear dimensions that takes a
 * sizeable fraction of a minute to construct? So it is suggested that Best
 * Practice among those who build physical models is to prebuild what you need
 * and load it all to the cache. Use GBuilder to do it for you. 
 * That said, it is obvious why the copy constructor was removed.
 * <br><br>
 * @version 2.0
 * @author Dr Alfred W Differ
 */
public final class Basis implements CanonicalBasis, Comparable<Basis> {

	/**
	 * This is just a factory method to help name a particular constructor. It is
	 * used in place of 'new Basis(byte)'.
	 * <br>
	 * @param numberOfGenerators Byte representing unique algebraic directions
	 * @return Basis Factory method returns a Basis with numberOfGenerators
	 */
	public static final Basis using(byte numberOfGenerators) {
		return new Basis(Generator.get(numberOfGenerators));
	}

	/**
	 * This is just a factory method to help name a particular constructor. It is
	 * used in place of 'new Basis(byte)'.
	 * <br>
	 * @param mxBlade Generator representing a pscalar with all directions.
	 * @return Basis Factory method returns a Basis with numberOfGenerators
	 */
	public static final Basis using(Generator mxBlade) {
		return new Basis(mxBlade); 
	}

	/**
	 * Deliver the powerset of generators present in the pscalar of a basis. Members of this set ARE the other blades.
	 * <br><br>
	 * This is O(n^2), so improvements here matter.
	 * <br><br>
	 * @param inSet is a set of generators (essentially a pscalar) to use in making a powerset
	 * @return Set of EnumSets of Generators. Each enumset is a blade, so the set is a basis
	 */
	protected final static Set<EnumSet<Generator>> powerSet(Set<Generator> inSet) {
		Set<EnumSet<Generator>> sets = new HashSet<EnumSet<Generator>>(inSet.size(), 0.75f);
		if (inSet.isEmpty()) {
			sets.add(EnumSet.noneOf(Generator.class));
			return sets;
		}
		List<Generator> list = new ArrayList<Generator>(inSet);
		Generator head = list.get(0);
		Set<Generator> tailset = new HashSet<Generator>(list.subList(1, list.size()));
		for (EnumSet<Generator> set : powerSet(tailset)) {
			EnumSet<Generator> newSet = EnumSet.noneOf(Generator.class);
			newSet.add(head);
			newSet.addAll(set);
			sets.add(newSet);
			sets.add(set);
		}
		return sets;
	}

	/**
	 * This list holds the representation of a Basis for the 'vector space'
	 * associated with an algebra. The list size is ALWAYS bladeCount which is
	 * ALWAYS 2^(# of generators available). Also, the list is ALWAYS ordered such
	 * that Blade keys ascend as one iterates along the list.
	 * <br><br>
	 * Every list entry is a blade. ArrayList DOES allow for null entries, but
	 * methods in this class MUST prevent that from happening.
	 * <br><br>
	 * While modern lingo refers to this as the canonical basis, Ken Greider tended
	 * to describe it as the EDDINGTON BASIS. The reason for that comes from the
	 * physical interpretation which he felt traced to Eddington. Greider preferred
	 * to avoid interpreting all the elements as 'vector' directions because that
	 * confused and conflated the geometric meaning for 'vector'. Most of them are
	 * much bigger than one-blades, so a different name that directed students
	 * toward Physics history seemed appropriate. In Clados, "Eddington Basis" is
	 * used if there is a chance of confusing an algebra's "Generator Basis" with
	 * the basis of the vector space spanned by all the blades.
	 */
	protected final ArrayList<Blade> bladeList;

	/**
	 * This integer is the number of grades in the algebra. It is one more than the
	 * number of generators and is used often enough to be worth keeping.
	 */
	private final byte gradeCount;

	/**
	 * This list is used for tracking of where grades start and stop in a bladeList.
	 * The difference from grade k to k+1 is binomial(GradeCount-1, k) =
	 * (GradeCount-1)! / (k! * ((GradeCount-1)-k)!) GradeRange[j] is the first
	 * position for a blade of grade j.
	 * <br><br>
	 * This list enables the CladosG library to avoid implementing a factorial
	 * method to repeatedly calculate binomial coefficients. Construction of the
	 * basis provides the information, so for the sake of efficiency they are 
	 * stored here for later use.
	 * <br><br>
	 * The size of this list is always the same as the grade count.
	 * <br><br>
	 * grade 0: The first entry always points to the start as that is where the
	 * first (and only) scalar blade is found.
	 * <br>
	 * grade 1: The second entry always points to the start of the one-blades.
	 * <br>
	 * grade 2: N+2 where N is the number of generators is where two-blades start.
	 * <br>
	 * grade N: The last entry always points to the blade that represents the
	 * pscalar in the basis.
	 * <br>
	 * All entries are calculated from binomial coefficients for the number of
	 * generators in the basis.
	 */
	private final ArrayList<Integer> gradeList;

	/**
	 * Unique string (hopefully) that provides a machine readable name more likely
	 * to be unique. Used by apps that need more than the human readable name to
	 * avoid duplicating objects unnecessarily.
	 */
	protected final String uuid;

	/**
	 * This is the basic constructor. It takes the number of generators as its only
	 * parameter. It can be instantiated on its own for demonstration purposes, but
	 * it has no awareness of the addition and multiplication operations in an
	 * algebra, so all it does is show the basis.
	 * <br><br>
	 * @param pGens byte This is the number of generators that make up the basis
	 */
	public Basis(byte pGens) {
		this(Generator.get(pGens));
	}

	/**
	 * This is the constructor that takes one generator and assumes all generators with smaller ordinals
	 * are to be used to create the basis. For example, offering E3 will result in a basis for {E1, E2, E3}.
	 * <br><br>
	 * It is not possible to construct a 'no generator' algebra with this method. Use Basis(byte pGens) for that.
	 * <br><br>
	 * @param pGen Generator that is the largest one in the set of generators to use to create the basis
	 */
	public Basis(Generator pGen) {
		uuid = UUID.randomUUID().toString();
		if (pGen != null) {
			gradeCount = (byte) (pGen.ord + 1);									//Initializing starts here
			gradeList = new ArrayList<Integer>(gradeCount);						//Exactly as many entries as basis grades
			bladeList = new ArrayList<Blade>(1 << pGen.ord);					//Exactly as many entries as 2^(gradeCount-1)
			
			switch (pGen.ord) {													//Now build the bladeList
				case 1 -> {
					bladeList.add(Blade.createScalarBlade(Generator.E1));		//For one generator it is easier to unroll the set up
					gradeList.add(Integer.valueOf(0));						//rather than use loops.
					bladeList.add(Blade.createPScalarBlade(Generator.E1));
					gradeList.add(Integer.valueOf(1));
					break;
				}
				default -> {													//Two or more generators -> use loops
					EnumSet<Generator> offer = EnumSet.range(GENERATOR_MIN, pGen); //Set of generators to use for basis
					TreeSet<Blade> sorted = new TreeSet<>(); 					//Natural order! This is how sort is avoided.
					for (EnumSet<Generator> pG : powerSet(offer))				//Magic(!) creating every blade as a set
						sorted.add(new Blade(pGen, pG)); 						//Adds in SORTED ORDER because... TreeSet
																				//The magic is in Blade's compareTo(Blade).
					bladeList.addAll(sorted);
					int gradeStart = 0;
					for (int grade = 0; grade < gradeCount; grade++) {
						gradeList.add(gradeStart);
						gradeStart += Blade.binomial(pGen.ord, grade);
					}
				}
			}
		} else {																//This is the "no generators" option. Just scalars.
			gradeCount = 1;														//It is easier to unroll the set up loops.
			gradeList = new ArrayList<Integer>(gradeCount);
			gradeList.add(Integer.valueOf(0));								//Scalar start location. Defaults.
			bladeList = new ArrayList<Blade>(1);
			bladeList.add(Blade.createBlade((byte)0));							//One Blade with maxGen = 0. Just a scalar.
		}
	}

	/**
	 * The stream returned contains blades that match the grade requested in the  parameter. It works like 
	 * the full bladeStream() but with a filtering on blade.rank().
	 * <br><br>
	 * There are silent ways this method fails. If the input grade falls outside the range in the basis, the 
	 * returned stream will be empty. This happens for negative grades and grades larger than the pscalar.
	 * <br><br>
	 * 
	 * <br><br>
	 * @param pIn byte identifying the grade of the blades to be streamed.
	 * @return Stream of Blades of the correct grade in the basis.
	 */
	@Override
	public Stream<Blade> bladeOfGradeStream(byte pIn) {
		return bladeList.stream().filter(blade -> blade.rank() == pIn);
	}

	/**
	 * The stream returned contains blades that match the grades requested in the mask parameter. Instead of
	 * matching grade bytes, though, a boolean mask is sent that is long enough to cover all possible grades
	 * in the bases. Where the mask array is true, that grade will be selected FOR in the stream. Where the 
	 * mask array is false, that grade will be selected AGAINST (filtered out) in the stream.
	 * <br><br>
	 * There are silent fail behaviors in this method. If the mask sent does not have a length that matches 
	 * the gradecount for the basis, an empty stream is returned. A null mask does the same thing. If all is
	 * well with the mask, this method works simply filters what bladeStream() would produce. Another way to
	 * look at it is it expands on what bladeOfGradeStream() produces by covering more than one grade.
	 * <br><br>
	 * @param pMask boolean mask array identifying the grades of the blades to be streamed.
	 * @return Stream of Blades of the correct grades in the basis.
	 */
	public Stream<Blade> bladeOfGradesStream(boolean[] pMask) {
		if (pMask == null || pMask.length != gradeCount)
			return Stream.empty();
    	return bladeList.stream().filter(blade -> pMask[blade.rank()]);
	}

	@Override
	public Stream<Blade> bladeStream() {
		return bladeList.stream();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) 							return true;
		if (obj == null) 							return false;
		if (getClass() != obj.getClass())			return false;
		if (gradeCount != ((Basis) obj).gradeCount)	return false;
													return true;
	}

	/**
	 * Reports the index location of a Blade in this basis, or -1 if the Blade
	 * does not belong to this generator space.
	 * <br><br>
	 * @param pIn Blade to be found
	 * @return integer index pointing to element of a list containing the Blade OR
	 *         -1 if the blade wasn't found.
	 */
	//@Override
	//public int find(Blade pIn) {
	//	if (hasBlade(pIn))
	//					return (pIn.key() + 1);			//Blade present, so index is key + 1
	//	else			return -1;						//Blade not present, so index = -1
	//}

	/**
	 * Return the number of independent blades in the basis. This is the same as the
	 * linear dimension of an algebra that uses this basis.
	 * <br><br>
	 * @return int
	 */
	@Override
	public int getBladeCount() {
		return bladeList.size();
	}

	/**
	 * Return the number of grades in the basis. Since there is no geometry in the
	 * basis this is a measure of the number of distinct generator subset types that
	 * can be formed where the element count determines the type. Because the empty
	 * set includes no generators, GradeCount will always be one more than the
	 * number of generators.
	 * <br><br>
	 * @return byte
	 */
	@Override
	public byte getGradeCount() {
		return gradeCount;
	}

	/**
	 * This method simply delivers the otherwise private grade range list. Useful
	 * for testing purposes, but should be avoided as much as possible.
	 * <br><br>
	 * @return ArrayList of Integers A list of grades boxed as Integers.
	 */
	@Override
	public ArrayList<Integer> getGrades() {
		return gradeList;
	}

	/**
	 * Get an index to the first blade of grade specified by the parameter.
	 * <br><br>
	 * @param p1 byte This is for choosing which grade index range to return.
	 * @return int Index within the basis where requested grade starts.
	 */
	@Override
	public int getGradeStart(byte p1) {
		if (this.validateGradeIndex(p1))
			return gradeList.get(p1).intValue();
		return -1;
	}

	/**
	 * Return the order rank for the blade at p1.
	 * <br><br>
	 * There is no telling what blade is at the indexed location.
	 * This just returns its order rank if the index is valid.
	 * <br><br>
	 * @param p1 zero-based index of the blade in the basis
	 * @return int
	 */
	@Override
	public int getKey(int p1) {
		if (this.validateBladeIndex(p1))
			return bladeList.get(p1).key();
		return -1;
	}

	@Override
	public Blade getPScalarBlade() {
		return bladeList.get(getBladeCount() - 1);
	}

	/**
	 * This is a special version of getGradeStart() that finds the highest grade.
	 * <br><br>
	 * @return int Index within the basis where pscalar grade starts.
	 */
	@Override
	public int getPScalarStart() {
		return gradeList.get(gradeCount - 1);
	}

	@Override
	public Blade getScalarBlade() {
		return bladeList.get(0);
	}

	/**
	 * Simple gettor method retrieves the Blade at the indexed position in the Basis.
	 * Note that a null can be returned from here if the index is out of range.
	 * <br><br>
	 * @param p1 integer index
	 * @return Blade at the indexed position.
	 */
	@Override
	public Blade getSingleBlade(int p1) {
		if (this.validateBladeIndex(p1))
			return bladeList.get(p1);
		return null;
	}

	@Override
	public IntStream gradeStream() {
		return IntStream.rangeClosed(0, gradeCount - 1);
	}

	@Override
	public boolean hasBlade(Blade pB) {
		if (pB == null)								return false;	//Nothing to test implies false
		if (pB.maxGenerator() != (gradeCount - 1))	return false;	//Not in the right space implies false

		return bladeList.get(pB.key()).key() == pB.key();			//Blade found at index position or not.
	}

	@Override
	public int hashCode() {
		return (int) getGradeCount();
	}

	@Override
	public IntStream keyStream() {
		return bladeList.stream().mapToInt(Blade::key);
	}

	/**
	 * This is a validator detects blade out of range issues. If one tries to name a
	 * blade by its index, it is always possible for the offered integer to be out
	 * of range.
	 * <br><br>
	 * @param pIn Short representing the integer index of the blade
	 * @return boolean True if parameter in the supported range [0, bladeCount]
	 */
	@Override
	public final boolean validateBladeIndex(int pIn) {
		return (pIn >= SCALARGRADE & pIn < getBladeCount());
	}

	/**
	 * This is a validator detects grade out of range issues. If one tries to name a
	 * grade by its index, it is always possible for the offered integer to be out
	 * of range.
	 * <br><br>
	 * @param pIn int representing the integer index of the grade
	 * @return boolean True if parameter in the supported range [0, bladeCount]
	 */
	@Override
	public final boolean validateGradeIndex(int pIn) {
		return (pIn >= SCALARGRADE & pIn < getGradeCount());
	}

	/**
	 * This is probably good enough for comparison. If two bases have the same grade count
	 * they are the same. I'm NOT trying to re-use Basis as a frame afterall.
	 * <br><br>
	 * @param pIn Basis the other Basis to compare to this one
	 * @return int comparison of the two Bases
	 */
	@Override
	public int compareTo(Basis pIn) {
		return (getGradeCount() < pIn.getGradeCount()) ? -1 : (getGradeCount() > pIn.getGradeCount() ? 1 : 0);
	}
}