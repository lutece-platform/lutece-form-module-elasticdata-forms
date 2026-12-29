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

import org.apache.commons.lang3.math.NumberUtils;
import org.apache.logging.log4j.LogManager;

import fr.paris.lutece.plugins.elasticdata.modules.forms.business.FormsDataSource;
import fr.paris.lutece.plugins.forms.business.FormResponse;
import fr.paris.lutece.plugins.forms.business.form.search.IndexerAction;
import fr.paris.lutece.plugins.forms.service.event.FormResponseEvent;
import fr.paris.lutece.portal.business.event.ResourceEvent;
import fr.paris.lutece.portal.service.event.EventAction;
import fr.paris.lutece.portal.service.event.Type;
import fr.paris.lutece.portal.service.util.RepeatedErrorLog;
import fr.paris.lutece.util.sql.TransactionManager;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.ObservesAsync;
import jakarta.inject.Inject;

@ApplicationScoped
public class FormResponseIndexerEventListener
{
    private static final RepeatedErrorLog REPEATED_ERRORS = new RepeatedErrorLog( LogManager.getLogger( ) );
    private static final String KEY_QUEUE = "elasticdata-forms.queue";

    @Inject
    FormsDataSource _formsDataSource;

    /**
     * handle the event for the added formResponse
     * 
     * @param event
     *            the event for the added formResponse
     */
    public void addedFormResponse( @ObservesAsync @Type(EventAction.CREATE) FormResponseEvent event )
    {
    	indexFormResponse( event, IndexerAction.TASK_CREATE );
    }
    
    /**
     * handle the event for the updated formResponse
     * 
     * @param event
     *            the event for the updated formResponse
     */
    public void updatedFormResponse( @ObservesAsync @Type(EventAction.UPDATE) FormResponseEvent event )
    {
        indexFormResponse( event, IndexerAction.TASK_CREATE );
    }

    /**
     * handle the event for the deleted formResponse
     * 
     * @param event
     *            the event for the deleted formResponse
     */
    public void deletedFormResponse( @ObservesAsync @Type(EventAction.REMOVE) FormResponseEvent event )
    {
    	indexFormResponse( event, IndexerAction.TASK_DELETE );
    }

    /**
     * handle the change of a form response by a workflow action: an action that only changes the state fires no {@link FormResponseEvent}, and the state is
     * indexed. The response is queued once the action is committed, and a failure is not given to the action.
     *
     * @param event
     *            the resource event
     */
    public void updatedResource( @Observes @Type( EventAction.UPDATE ) ResourceEvent event )
    {
        String strIdResource = event.getIdResource( );

        // the id may be a wildcard (action of a plugin on all the resources of a type)
        if ( FormResponse.RESOURCE_TYPE.equals( event.getTypeResource( ) ) && NumberUtils.isDigits( strIdResource ) )
        {
            TransactionManager.runAfterCommit( null, ( ) -> queueFormResponse( strIdResource ) );
        }
    }

    /**
     * Queue the indexing of a form response changed by a workflow action
     *
     * @param strIdFormResponse
     *            the id of the form response
     */
    private void queueFormResponse( String strIdFormResponse )
    {
        try
        {
            _formsDataSource.indexDocument( Integer.parseInt( strIdFormResponse ), IndexerAction.TASK_CREATE );
            REPEATED_ERRORS.end( KEY_QUEUE );
        }
        catch( RuntimeException e )
        {
            REPEATED_ERRORS.errorWithoutMessages( KEY_QUEUE, "The form response " + strIdFormResponse
                    + " changed by a workflow action is not queued: the Elasticsearch index keeps its previous state until its next change or the next full indexing", e );
        }
    }

    private void indexFormResponse( FormResponseEvent event, int nIdTask )
    {
    	_formsDataSource.indexDocument( event.getFormResponseId( ), nIdTask );
    }
}
