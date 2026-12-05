package org.hibernate.orm.test.mapping.encrypted;

import java.sql.SQLException;

import org.hibernate.dialect.OracleDialect;
import org.hibernate.dialect.PostgreSQLDialect;
import org.hibernate.testing.orm.junit.SessionFactoryScope;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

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
		else if ( dialect instanceof OracleDialect ) {
			scope.inSession( session -> session.doWork( connection -> {
				try ( var statement = connection.createStatement() ) {
					statement.execute( "select dbms_crypto.randombytes(1) from dual" );
				}
				catch (SQLException e) {
					// Test Pilot provisions users without this grant and exposes no admin connection.
					// The container database grants it in db.sh, so these tests run there.
					assumeTrue( e.getErrorCode() != 904 && e.getErrorCode() != 1031,
							"Oracle encryption tests require GRANT EXECUTE ON SYS.DBMS_CRYPTO to the test user" );
					throw e;
				}
			} ) );
		}
	}
}
