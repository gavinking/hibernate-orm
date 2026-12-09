package org.hibernate.orm.test.pagination;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import org.hibernate.query.SelectionQuery;

import org.hibernate.testing.orm.junit.DomainModel;
import org.hibernate.testing.orm.junit.Jira;
import org.hibernate.testing.orm.junit.SessionFactory;
import org.hibernate.testing.orm.junit.SessionFactoryScope;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/// A query which selects the children which two parents share, and fetches the
/// grandchildren of each child. Without `distinct`, a child is a result for each
/// of its parents, and with `distinct`, it's a single result. Either way, every
/// result has the complete collection of grandchildren, and the list, a page, the
/// stream, and the count of the results agree.
@DomainModel(annotatedClasses = {
		DistinctCollectionFetchPaginationTest.Parent.class,
		DistinctCollectionFetchPaginationTest.Child.class,
		DistinctCollectionFetchPaginationTest.Grandchild.class
})
@SessionFactory
public class DistinctCollectionFetchPaginationTest {

	private static final String ROWS =
			"select c from Parent p join p.children c left join fetch c.grandchildren order by p.id, c.id";

	private static final String DISTINCT =
			"select distinct c from Parent p join p.children c left join fetch c.grandchildren order by c.id";

	@BeforeAll
	void createTestData(SessionFactoryScope scope) {
		scope.inTransaction( session -> {
			final var first = new Child( 1 );
			final var second = new Child( 2 );
			session.persist( first );
			session.persist( second );
			for ( int id = 1; id <= 2; id++ ) {
				final var parent = new Parent( id );
				parent.children.add( first );
				parent.children.add( second );
				session.persist( parent );
			}
			session.persist( new Grandchild( 1, first ) );
			session.persist( new Grandchild( 2, first ) );
			session.persist( new Grandchild( 3, second ) );
		} );
	}

	@AfterAll
	void dropTestData(SessionFactoryScope scope) {
		scope.dropData();
	}

	@Test
	@Jira("https://hibernate.atlassian.net/browse/HHH-20178")
	void rows(SessionFactoryScope scope) {
		assertChildren( scope, ROWS, query -> query, 1, 2, 1, 2 );
		assertChildren( scope, ROWS, query -> query.setFirstResult( 1 ).setMaxResults( 2 ), 2, 1 );
		assertStreamAndCount( scope, ROWS, 1, 2, 1, 2 );
	}

	@Test
	@Jira("https://hibernate.atlassian.net/browse/HHH-20178")
	void distinct(SessionFactoryScope scope) {
		assertChildren( scope, DISTINCT, query -> query, 1, 2 );
		assertChildren( scope, DISTINCT, query -> query.setMaxResults( 1 ), 1 );
		assertChildren( scope, DISTINCT, query -> query.setFirstResult( 1 ).setMaxResults( 2 ), 2 );
		assertStreamAndCount( scope, DISTINCT, 1, 2 );
	}

	private static void assertChildren(
			SessionFactoryScope scope,
			String hql,
			UnaryOperator<SelectionQuery<Child>> paginate,
			Integer... expectedIds) {
		scope.inTransaction( session -> {
			final var children = paginate.apply( session.createSelectionQuery( hql, Child.class ) ).getResultList();
			assertThat( children ).extracting( child -> child.id ).containsExactly( expectedIds );
			assertCompleteGrandchildren( children );
		} );
	}

	private static void assertStreamAndCount(SessionFactoryScope scope, String hql, Integer... expectedIds) {
		scope.inTransaction( session -> {
			final List<Child> children;
			try ( var stream = session.createSelectionQuery( hql, Child.class ).getResultStream() ) {
				children = stream.toList();
			}
			assertThat( children ).extracting( child -> child.id ).containsExactly( expectedIds );
			assertCompleteGrandchildren( children );
			assertThat( session.createSelectionQuery( hql, Child.class ).getResultCount() )
					.isEqualTo( expectedIds.length );
		} );
	}

	private static void assertCompleteGrandchildren(List<Child> children) {
		for ( var child : children ) {
			assertThat( child.grandchildren ).hasSize( child.id == 1 ? 2 : 1 );
		}
	}

	@Entity(name = "Parent")
	static class Parent {
		@Id
		Integer id;

		@ManyToMany
		List<Child> children = new ArrayList<>();

		Parent() {
		}

		Parent(Integer id) {
			this.id = id;
		}
	}

	@Entity(name = "Child")
	static class Child {
		@Id
		Integer id;

		@OneToMany(mappedBy = "child")
		List<Grandchild> grandchildren = new ArrayList<>();

		Child() {
		}

		Child(Integer id) {
			this.id = id;
		}
	}

	@Entity(name = "Grandchild")
	static class Grandchild {
		@Id
		Integer id;

		@ManyToOne
		Child child;

		Grandchild() {
		}

		Grandchild(Integer id, Child child) {
			this.id = id;
			this.child = child;
		}
	}
}
