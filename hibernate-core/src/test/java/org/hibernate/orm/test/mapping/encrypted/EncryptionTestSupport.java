package org.hibernate.orm.test.mapping.encrypted;

import org.hibernate.dialect.PostgreSQLDialect;
import org.hibernate.testing.orm.junit.SessionFactoryScope;

final class EncryptionTestSupport {
	private EncryptionTestSupport() {
	}

	static void prepare(SessionFactoryScope scope) {
		final var dialect = scope.getSessionFactory().getJdbcServices().getDialect();
		if ( dialect instanceof PostgreSQLDialect ) {
			scope.inTransaction( session -> session.doWork( connection -> {
				try ( var statement = connection.createStatement() ) {
					statement.execute( "create extension if not exists pgcrypto" );
				}
			} ) );
		}
	}
}
