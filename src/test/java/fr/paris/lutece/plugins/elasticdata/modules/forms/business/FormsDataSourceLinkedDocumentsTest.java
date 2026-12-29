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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;

/**
 * Query of the history documents removed with their form response
 */
public class FormsDataSourceLinkedDocumentsTest extends LuteceTestCase
{
    @Inject
    private FormsDataSource _formsDataSource;

    /**
     * Only the history documents of the responses, with numbers. An identifier that is not a number is left out.
     */
    @Test
    public void testHistoryOfTheResponses( )
    {
        JSONArray filter = new JSONObject( _formsDataSource.getLinkedDocumentsQuery( List.of( "5", "abc", "12" ) ) ).getJSONObject( "bool" )
                .getJSONArray( "filter" );

        assertEquals( 2, filter.length( ) );
        assertTrue( new JSONObject( "{\"terms\":{\"formResponseId\":[5,12]}}" ).similar( filter.get( 0 ) ) );
        assertTrue( new JSONObject( "{\"match\":{\"documentTypeName\":\"formResponseHistory\"}}" ).similar( filter.get( 1 ) ) );
    }

    /**
     * Without a valid identifier, there is no query
     */
    @Test
    public void testNoResponse( )
    {
        assertNull( _formsDataSource.getLinkedDocumentsQuery( List.of( "abc", "0", "99999999999" ) ) );
        assertNull( _formsDataSource.getLinkedDocumentsQuery( List.of( ) ) );
    }
}
