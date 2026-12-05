package org.hibernate.sql.exec.spi;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.hibernate.Incubating;
import org.hibernate.SPI;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.metamodel.mapping.JdbcMapping;
import org.hibernate.sql.exec.internal.AbstractJdbcParameter;

import static org.hibernate.SPI.Role.IMPLEMENT;
import static org.hibernate.SPI.Role.USE;

/// A JDBC parameter which obtains its value from the session when the statement
/// is executed, independently of the [JdbcParameterBindings]. Such a parameter
/// may occur in the expressions of a
/// [org.hibernate.metamodel.mapping.ColumnValueTransformer], and therefore in
/// statements which are executed without parameter bindings, including entity
/// mutations. It is always rendered as a JDBC parameter, never as a literal.
///
/// The methods declared by this class are its provider-facing contract.
/// Provider code must not depend on the internal superclass used to share
/// implementation inside Hibernate.
///
/// @since 8.1
@Incubating(since = "8.1")
@SPI({ USE, IMPLEMENT })
public abstract class SessionJdbcParameter extends AbstractJdbcParameter {
	@SPI(IMPLEMENT)
	protected SessionJdbcParameter(JdbcMapping jdbcMapping) {
		super( jdbcMapping );
	}

	@Override
	public final void bindParameterValue(PreparedStatement statement, int position,
			JdbcParameterBindings bindings, ExecutionContext context) throws SQLException {
		bindSessionValue( statement, position, context.getSession() );
	}

	@Override
	public final boolean isSessionBound() {
		return true;
	}

	@Override
	public abstract void bindSessionValue(PreparedStatement statement, int position,
			SharedSessionContractImplementor session) throws SQLException;
}
