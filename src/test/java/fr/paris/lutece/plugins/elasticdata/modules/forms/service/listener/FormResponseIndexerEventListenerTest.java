/*
 * Copyright (c) 2002-2020, City of Paris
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
package fr.paris.lutece.plugins.elasticdata.modules.forms.service.listener;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.elasticdata.modules.forms.business.FormsDataSource;
import fr.paris.lutece.plugins.forms.business.FormResponse;
import fr.paris.lutece.plugins.forms.business.form.search.IndexerAction;
import fr.paris.lutece.portal.business.event.ResourceEvent;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.util.sql.TransactionManager;

/**
 * A workflow action that only changes the state of a form response queues its indexing, once the action is committed
 */
public class FormResponseIndexerEventListenerTest extends LuteceTestCase
{
    private final List<String> _listQueued = new ArrayList<>( );

    /** The instance of the test may be shared by its methods */
    @BeforeEach
    protected void clearQueue( )
    {
        _listQueued.clear( );
    }

    private FormResponseIndexerEventListener listener( boolean bFailure )
    {
        FormResponseIndexerEventListener listener = new FormResponseIndexerEventListener( );
        listener._formsDataSource = new FormsDataSource( )
        {
            @Override
            public void indexDocument( int nIdResource, int nIdTask )
            {
                if ( bFailure )
                {
                    throw new IllegalStateException( "queue not available" );
                }
                _listQueued.add( nIdResource + ":" + nIdTask );
            }
        };
        return listener;
    }

    private static ResourceEvent event( String strType, String strId )
    {
        ResourceEvent event = new ResourceEvent( );
        event.setTypeResource( strType );
        event.setIdResource( strId );
        return event;
    }

    @Test
    public void testChangeOfStateIsQueued( )
    {
        listener( false ).updatedResource( event( FormResponse.RESOURCE_TYPE, "42" ) );
        assertEquals( List.of( "42:" + IndexerAction.TASK_CREATE ), _listQueued );
    }

    @Test
    public void testOtherResourcesAreIgnored( )
    {
        FormResponseIndexerEventListener listener = listener( false );
        listener.updatedResource( event( "OTHER_TYPE", "42" ) );
        listener.updatedResource( event( FormResponse.RESOURCE_TYPE, "*" ) );
        listener.updatedResource( event( FormResponse.RESOURCE_TYPE, null ) );
        assertTrue( _listQueued.isEmpty( ), _listQueued.toString( ) );
    }

    @Test
    public void testQueuedAfterTheCommitOnly( )
    {
        FormResponseIndexerEventListener listener = listener( false );

        TransactionManager.beginTransaction( null );
        listener.updatedResource( event( FormResponse.RESOURCE_TYPE, "42" ) );
        assertTrue( _listQueued.isEmpty( ), "not before the commit" );
        TransactionManager.commitTransaction( null );
        assertEquals( 1, _listQueued.size( ), "after the commit" );

        TransactionManager.beginTransaction( null );
        listener.updatedResource( event( FormResponse.RESOURCE_TYPE, "43" ) );
        TransactionManager.rollBack( null );
        assertEquals( 1, _listQueued.size( ), "not after a rollback" );
    }

    @Test
    public void testAFailureIsNotGivenToTheAction( )
    {
        listener( true ).updatedResource( event( FormResponse.RESOURCE_TYPE, "42" ) );
        assertTrue( _listQueued.isEmpty( ) );
    }
}
