package org.hibernate.sql.exec.spi;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import org.hibernate.Incubating;
import org.hibernate.engine.spi.SharedSessionContractImplementor;

/**
 * Performs parameter value binding to a JDBC PreparedStatement.
 *
 * @author Steve Ebersole
 * @author John O'Hara
 */
@Incubating(since = "6.0", group = "sql-execution")
public interface JdbcParameterBinder {

	JdbcParameterBinder NOOP = (statement, startPosition, jdbcParameterBindings, executionContext) -> {};

	/**
	 * Bind the appropriate value in the JDBC statement
	 */
	void bindParameterValue(
			PreparedStatement statement,
			int startPosition,
			JdbcParameterBindings jdbcParameterBindings,
			ExecutionContext executionContext) throws SQLException;

	/// Whether this binder obtains its value from the session, independently
	/// of the [JdbcParameterBindings]. A statement which is executed without
	/// parameter bindings, for example, an entity mutation, binds the value of
	/// such a binder using [#bindSessionValue].
	///
	/// @see SessionJdbcParameter
	///
	/// @since 8.1
	@Incubating(since = "8.1")
	default boolean isSessionBound() {
		return false;
	}

	/// Bind the value which this binder obtains from the session.
	///
	/// @see #isSessionBound()
	///
	/// @since 8.1
	@Incubating(since = "8.1")
	default void bindSessionValue(
			PreparedStatement statement,
			int position,
			SharedSessionContractImplementor session) throws SQLException {
		throw new UnsupportedOperationException( "Parameter does not obtain its value from the session" );
	}

	/// Bind the values of the [session-bound][#isSessionBound] binders among the
	/// given binders of a statement.
	///
	/// @param offset the number of JDBC parameters preceding the given binders
	/// @return the number of session parameters bound
	///
	/// @since 8.1
	@Incubating(since = "8.1")
	static int bindSessionValues(
			PreparedStatement statement,
			List<? extends JdbcParameterBinder> binders,
			int offset,
			SharedSessionContractImplementor session
	) {
		int bound = 0;
		try {
			for ( int i = 0; i < binders.size(); i++ ) {
				final var binder = binders.get( i );
				if ( binder.isSessionBound() ) {
					binder.bindSessionValue( statement, offset + i + 1, session );
					bound++;
				}
			}
		}
		catch (SQLException e) {
			throw session.getJdbcServices().getSqlExceptionHelper()
					.convert( e, "Unable to bind session parameter" );
		}
		return bound;
	}
}
