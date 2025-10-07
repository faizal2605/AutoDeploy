package PushNotifGWHandler;

// -----( IS Java Code Template v1.2

import com.wm.data.*;
import com.wm.util.Values;
import com.wm.app.b2b.server.Service;
import com.wm.app.b2b.server.ServiceException;
// --- <<IS-START-IMPORTS>> ---
import com.wm.lang.ns.NSName;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import com.softwareag.util.IDataMap;
// --- <<IS-END-IMPORTS>> ---

public final class utils

{
	// ---( internal utility methods )---

	final static utils _instance = new utils();

	static utils _newInstance() { return new utils(); }

	static utils _cast(Object o) { return (utils)o; }

	// ---( server methods )---




	public static final void getCurrentMinute (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(getCurrentMinute)>> ---
		// @sigtype java 3.5
		// [i] field:0:required fromMinuteRange
		// [o] field:0:required epochMinute
		// [o] field:0:required fromMinute
		IDataMap idm = new IDataMap(pipeline);
		
		String fromMinuteRange = idm.getAsString("fromMinuteRange");
		long fromMins= 5L;
		
		try{
			fromMins = Long.parseLong(fromMinuteRange);
		}catch(Exception e){
			fromMins = 5L;
		}
		
		
		ZonedDateTime zdt = ZonedDateTime.now();
		
		ZonedDateTime zdt2 = ZonedDateTime.of(zdt.getYear(), zdt.getMonthValue(), zdt.getDayOfMonth(), zdt.getHour(), zdt.getMinute(), 0, 0, ZoneId.systemDefault());
		ZonedDateTime zdt3 = zdt2.minusMinutes(fromMins);
		
		idm.put("epochMinute",  zdt2.toInstant().toEpochMilli()/1000 +"");
		idm.put("fromMinute", zdt3.toInstant().toEpochMilli()/1000 +"");
			
		// --- <<IS-END>> ---

                
	}



	public static final void mergeDocument (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(mergeDocument)>> ---
		// @sigtype java 3.5
		// [i] record:0:required originalDocument
		// [i] record:0:required updatedDocument
		
		
		// pipeline
		IDataCursor pipelineCursor = pipeline.getCursor();
		
			// originalDocument
			IData	originalDocument = IDataUtil.getIData( pipelineCursor, "originalDocument" );
			if ( originalDocument != null)
			{
			}
		
			// updatedDocument
			IData	updatedDocument = IDataUtil.getIData( pipelineCursor, "updatedDocument" );
			if ( updatedDocument != null)
			{
			}
			
			IDataUtil.merge(updatedDocument, originalDocument);
		pipelineCursor.destroy();
		
		// pipeline
		
			
		// --- <<IS-END>> ---

                
	}



	public static final void processPublishNotificationThreaded (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(processPublishNotificationThreaded)>> ---
		// @sigtype java 3.5
		// [i] field:0:required batchTime
		// [i] field:0:required offset
		// [i] field:0:required fetchCount
			
		
		// pipeline
		IDataCursor pipelineCursor = pipeline.getCursor();
			String	batchTime = IDataUtil.getString( pipelineCursor, "batchTime" );
			String	offset = IDataUtil.getString( pipelineCursor, "offset" );
			String	fetchCount = IDataUtil.getString( pipelineCursor, "fetchCount" );
		pipelineCursor.destroy();
		
		IDataMap input = new IDataMap();
		
		input.put("batchTime", batchTime);
		input.put("offset", offset);
		input.put("fetchCount", fetchCount);
		
		// pipeline
		
		NSName ns = NSName.create("PushNotifGWHandler.services:publishScheduleNotification");
		Service.doThreadInvoke(ns, input.getIData());
		
		// pipeline
			
		// --- <<IS-END>> ---

                
	}



	public static final void removeEmptyTagsFromIData (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(removeEmptyTagsFromIData)>> ---
		// @sigtype java 3.5
		// [i] record:0:required input
		// [o] record:0:required output
		// pipeline
		IDataCursor pipelineCursor = pipeline.getCursor();
		
			// input
			IData	input = IDataUtil.getIData( pipelineCursor, "input" );
			if ( input != null)
			{
			}
		pipelineCursor.destroy();
		
		IDataCursor inputCursor = input.getCursor();
		Object str = null;
		String key = null;
		while(inputCursor.next()){
			str = inputCursor.getValue();
			if(str instanceof String){
				key = (String)str;
				if(key.equals("")||key.equals(" ")||key.equals("   ")){
					inputCursor.setValue(null);
				}
				
			}
		}
		
		inputCursor.destroy();
		
		// pipeline
		IDataCursor pipelineCursor_1 = pipeline.getCursor();
		
		// output
		IData	output = IDataFactory.create();
		IDataUtil.put( pipelineCursor_1, "output", input );
		pipelineCursor_1.destroy();
		
			
		// --- <<IS-END>> ---

                
	}



	public static final void validateScheduleDeliveryTime (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(validateScheduleDeliveryTime)>> ---
		// @sigtype java 3.5
		// [i] field:0:required scheduleDeliveryTime
		// [i] field:0:required schedulingDelay
		// [i] field:0:required maxScheduling
		// [o] field:0:required isValid
		// [o] field:0:required reason
		// [o] field:0:required epochScheduleTime
		IDataMap idm = new IDataMap(pipeline);
		
		String scheduleDeliveryTime = idm.getAsString("scheduleDeliveryTime");
		String schedulingDelay = idm.getAsString("schedulingDelay");
		String maxScheduling = idm.getAsString("maxScheduling");
		
		if(scheduleDeliveryTime ==null ||schedulingDelay == null ||  scheduleDeliveryTime.equals("") || schedulingDelay.equals("")){
			idm.put("isValid", "false");
			idm.put("reason", "Invalid schedule devlivery time");
			return; 
		}
		
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		LocalDateTime scheduleTime = LocalDateTime.parse(scheduleDeliveryTime, formatter);
		LocalDateTime currentTime = LocalDateTime.now();
		
		if(currentTime.plusMinutes(Long.parseLong(schedulingDelay)).isAfter(scheduleTime)){
			idm.put("isValid", "false");
			idm.put("reason", "schedule devlivery time is too short");
			return;
		}
		
		if(currentTime.plusDays(Long.parseLong(maxScheduling)).isBefore(scheduleTime)){
			idm.put("isValid", "false");
			idm.put("reason", "schedule devlivery time is too long");
			return;
		}
		
		long scheduleTimeInLong = scheduleTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() / 1000;
		
		idm.put("isValid", "true");
		idm.put("reason", "");
		idm.put("epochScheduleTime", scheduleTimeInLong+"");
					
		// --- <<IS-END>> ---

                
	}
}

