package org.hibernate.sql.ast.internal.encryption;

import java.util.List;

import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.metamodel.mapping.JdbcMappingContainer;
import org.hibernate.query.sqm.produce.function.internal.PatternRenderer;
import org.hibernate.sql.ast.spi.query.expression.Expression;
import org.hibernate.sql.ast.spi.query.expression.SelfRenderingExpression;
import org.hibernate.sql.ast.spi.translation.SqlAstTranslator;
import org.hibernate.sql.spi.SqlAppender;

/// An encryption or decryption function applied to a value, rendered from an
/// [EncryptionSupport][org.hibernate.dialect.encryption.spi.EncryptionSupport]
/// pattern, where `?1` is the value and `?2` the key.
record EncryptedExpression(Expression value, PatternRenderer pattern, EncryptionTransformer transformer)
		implements SelfRenderingExpression {
	@Override
	public JdbcMappingContainer getExpressionType() {
		return value.getExpressionType();
	}

	@Override
	public void renderToSql(SqlAppender appender, SqlAstTranslator<?> walker, SessionFactoryImplementor factory) {
		pattern.render( appender, List.of( value, transformer.keyParameter() ), walker );
	}
}
