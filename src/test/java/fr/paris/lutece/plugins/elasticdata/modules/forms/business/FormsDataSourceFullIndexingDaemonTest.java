/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.elasticdata.modules.forms.business;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;

/**
 * Covers the setting that makes the full indexing daemon of plugin-elasticdata index the forms data source. The test configuration
 * (src/test/resources/META-INF/microprofile-config.properties) sets it to true.
 */
public class FormsDataSourceFullIndexingDaemonTest extends LuteceTestCase
{
    private static final String PROPERTY_FULL_INDEXING_DAEMON = "elasticdata-forms.formsDataSource.fullIndexingDaemon";
    private static final String PATH_PROPERTIES = "webapp/WEB-INF/conf/plugins/elasticdata-forms.properties";

    @Inject
    private FormsDataSource _dataSource;

    /**
     * The injected data source follows the configured setting
     */
    @Test
    public void testDaemonUsedWhenSet( )
    {
        assertTrue( _dataSource.usesFullIndexingDaemon( ) );
    }

    /**
     * The setting is declared in the properties of the module and keeps the daemon off by default
     *
     * @throws IOException
     *             if the properties file cannot be read
     */
    @Test
    public void testDaemonNotUsedByDefault( ) throws IOException
    {
        Properties properties = new Properties( );
        try ( InputStream in = Files.newInputStream( Path.of( PATH_PROPERTIES ) ) )
        {
            properties.load( in );
        }
        assertEquals( "false", properties.getProperty( PROPERTY_FULL_INDEXING_DAEMON ) );
    }
}
