package com.logistream.repository;

import com.logistream.database.Database;
import com.logistream.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** JDBC persistence for proof-of-delivery, attempts, notifications, returns and delay history. */
public class DeliveryOperationsRepository {
    private final Map<Long,String> demoOtp = new ConcurrentHashMap<>();
    private final Map<Long,DeliveryConfirmation> demoDeliveries = new ConcurrentHashMap<>();
    private final Map<Long,List<DeliveryAttempt>> demoAttempts = new ConcurrentHashMap<>();
    private final Map<Long,List<ReturnCheckpoint>> demoReturnStops = new ConcurrentHashMap<>();
    private final Map<Long,String> demoReturnReasons = new ConcurrentHashMap<>();
    private final List<String> demoNotifications = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final List<DelayAlert> demoDelays = new java.util.concurrent.CopyOnWriteArrayList<>();

    public void saveOtp(long id,String hash,LocalDateTime expiresAt) {
        if (!Database.isAvailable()) { demoOtp.put(id,hash+"|"+expiresAt); return; }
        update("INSERT INTO delivery_otps(shipment_id,otp_hash,expires_at,used) VALUES(?,?,?,FALSE) ON DUPLICATE KEY UPDATE otp_hash=VALUES(otp_hash),expires_at=VALUES(expires_at),used=FALSE", p->{p.setLong(1,id);p.setString(2,hash);p.setTimestamp(3,Timestamp.valueOf(expiresAt));});
    }
    public boolean consumeOtp(long id,String hash,LocalDateTime now) {
        if (!Database.isAvailable()) { String v=demoOtp.get(id); if(v==null)return false; String[] a=v.split("\\|",2); if(!a[0].equals(hash)||now.isAfter(LocalDateTime.parse(a[1])))return false; return demoOtp.remove(id,v); }
        return updateCount("UPDATE delivery_otps SET used=TRUE WHERE shipment_id=? AND otp_hash=? AND used=FALSE AND expires_at>=?",p->{p.setLong(1,id);p.setString(2,hash);p.setTimestamp(3,Timestamp.valueOf(now));})==1;
    }
    public void saveDelivery(DeliveryConfirmation d) {
        if (!Database.isAvailable()) { demoDeliveries.put(d.shipmentId(),d); return; }
        update("INSERT INTO delivery_confirmations(shipment_id,receiver_name,delivered_at,remarks) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE receiver_name=VALUES(receiver_name),delivered_at=VALUES(delivered_at),remarks=VALUES(remarks)",p->{p.setLong(1,d.shipmentId());p.setString(2,d.receiverName());p.setTimestamp(3,Timestamp.valueOf(d.deliveredAt()));p.setString(4,d.remarks());});
    }
    public Optional<DeliveryConfirmation> deliveryConfirmation(long id) {
        if(!Database.isAvailable())return Optional.ofNullable(demoDeliveries.get(id));
        final DeliveryConfirmation[] found={null};query("SELECT receiver_name,delivered_at,remarks FROM delivery_confirmations WHERE shipment_id=?",p->p.setLong(1,id),r->found[0]=new DeliveryConfirmation(id,r.getString("receiver_name"),r.getTimestamp("delivered_at").toLocalDateTime(),r.getString("remarks")));return Optional.ofNullable(found[0]);
    }
    public void addAttempt(DeliveryAttempt a) {
        if (!Database.isAvailable()) { demoAttempts.computeIfAbsent(a.shipmentId(),k->Collections.synchronizedList(new ArrayList<>())).add(a); return; }
        update("INSERT INTO delivery_attempts(shipment_id,attempt_no,failure_reason,attempted_at,rescheduled_for) VALUES(?,?,?,?,?)",p->{p.setLong(1,a.shipmentId());p.setInt(2,a.attemptNo());p.setString(3,a.reason());p.setTimestamp(4,Timestamp.valueOf(a.attemptedAt()));if(a.rescheduledFor()==null)p.setNull(5,Types.TIMESTAMP);else p.setTimestamp(5,Timestamp.valueOf(a.rescheduledFor()));});
    }
    public List<DeliveryAttempt> attempts(long id) {
        if (!Database.isAvailable()) {List<DeliveryAttempt> list=demoAttempts.getOrDefault(id,List.of());synchronized(list){return List.copyOf(list);}}
        List<DeliveryAttempt> out=new ArrayList<>(); query("SELECT * FROM delivery_attempts WHERE shipment_id=? ORDER BY attempt_no",p->p.setLong(1,id),r->out.add(new DeliveryAttempt(id,r.getInt("attempt_no"),r.getString("failure_reason"),r.getTimestamp("attempted_at").toLocalDateTime(),r.getTimestamp("rescheduled_for")==null?null:r.getTimestamp("rescheduled_for").toLocalDateTime()))); return out;
    }
    public void notifyCustomer(long id,String message) {
        if (!Database.isAvailable()) { demoNotifications.add("Shipment "+id+": "+message); return; }
        update("INSERT INTO customer_notifications(shipment_id,message) VALUES(?,?)",p->{p.setLong(1,id);p.setString(2,message);});
    }
    public List<String> notifications(long id) {
        if(!Database.isAvailable()) return demoNotifications.stream().filter(v->v.startsWith("Shipment "+id+":")).toList();
        List<String> out=new ArrayList<>();query("SELECT message FROM customer_notifications WHERE shipment_id=? ORDER BY created_at",p->p.setLong(1,id),r->out.add(r.getString(1)));return out;
    }
    public boolean hasReturnRequest(long id) {
        if(!Database.isAvailable())return demoReturnReasons.containsKey(id);
        final boolean[] found={false};query("SELECT return_id FROM return_requests WHERE shipment_id=? LIMIT 1",p->p.setLong(1,id),r->found[0]=true);return found[0];
    }
    public void saveReturnRequest(long id,String reason) {
        if(!Database.isAvailable()){demoReturnReasons.put(id,reason);return;}
        update("INSERT INTO return_requests(shipment_id,reason,status) VALUES(?,?,'INITIATED')",p->{p.setLong(1,id);p.setString(2,reason);});
    }
    public void completeReturnRequest(long id) {
        if(!Database.isAvailable())return;
        update("UPDATE return_requests SET status='COMPLETED',completed_at=NOW() WHERE shipment_id=? AND status='INITIATED'",p->p.setLong(1,id));
    }
    public Optional<LocalDateTime> latestReschedule(long id) {
        if(!Database.isAvailable()) return attempts(id).stream().reduce((a,b)->b).map(DeliveryAttempt::rescheduledFor);
        final LocalDateTime[] value={null};query("SELECT rescheduled_for FROM delivery_attempts WHERE shipment_id=? ORDER BY attempt_no DESC LIMIT 1",p->p.setLong(1,id),r->{Timestamp t=r.getTimestamp(1);if(t!=null)value[0]=t.toLocalDateTime();});return Optional.ofNullable(value[0]);
    }
    public void saveReturnCheckpoint(ReturnCheckpoint cp) {
        if (!Database.isAvailable()) { List<ReturnCheckpoint> list=demoReturnStops.computeIfAbsent(cp.shipmentId(),k->Collections.synchronizedList(new ArrayList<>())); synchronized(list){ list.removeIf(old->old.sequenceNo()==cp.sequenceNo()); list.add(cp); list.sort(Comparator.comparingInt(ReturnCheckpoint::sequenceNo)); } return; }
        update("INSERT INTO return_checkpoints(shipment_id,sequence_no,location,arrived_at,departed_at) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE arrived_at=COALESCE(VALUES(arrived_at),arrived_at),departed_at=COALESCE(VALUES(departed_at),departed_at)",p->{p.setLong(1,cp.shipmentId());p.setInt(2,cp.sequenceNo());p.setString(3,cp.location());if(cp.arrivedAt()==null)p.setNull(4,Types.TIMESTAMP);else p.setTimestamp(4,Timestamp.valueOf(cp.arrivedAt()));if(cp.departedAt()==null)p.setNull(5,Types.TIMESTAMP);else p.setTimestamp(5,Timestamp.valueOf(cp.departedAt()));});
    }
    public List<ReturnCheckpoint> returnTimeline(long id) {
        if (!Database.isAvailable()) {List<ReturnCheckpoint> list=demoReturnStops.getOrDefault(id,List.of());synchronized(list){return List.copyOf(list);}}
        List<ReturnCheckpoint> out=new ArrayList<>(); query("SELECT * FROM return_checkpoints WHERE shipment_id=? ORDER BY sequence_no",p->p.setLong(1,id),r->out.add(new ReturnCheckpoint(id,r.getInt("sequence_no"),r.getString("location"),r.getTimestamp("arrived_at")==null?null:r.getTimestamp("arrived_at").toLocalDateTime(),r.getTimestamp("departed_at")==null?null:r.getTimestamp("departed_at").toLocalDateTime())));return out;
    }
    public boolean hasDelayAlert(long shipmentId,int checkpointNo) {
        if(!Database.isAvailable())return demoDelays.stream().anyMatch(a->a.shipmentId()==shipmentId&&a.checkpointNo()==checkpointNo);
        final boolean[] found={false};query("SELECT delay_alert_id FROM delay_alerts WHERE shipment_id=? AND checkpoint_no=? LIMIT 1",p->{p.setLong(1,shipmentId);p.setInt(2,checkpointNo);},r->found[0]=true);return found[0];
    }
    public void saveDelay(DelayAlert a) {
        if (!Database.isAvailable()) { demoDelays.add(a); return; }
        update("INSERT INTO delay_alerts(shipment_id,checkpoint_no,message,created_at,revised_eta) VALUES(?,?,?,?,?)",p->{p.setLong(1,a.shipmentId());p.setInt(2,a.checkpointNo());p.setString(3,a.message());p.setTimestamp(4,Timestamp.valueOf(a.createdAt()));p.setTimestamp(5,Timestamp.valueOf(a.revisedEta()));});
    }
    public List<DelayAlert> delays() {
        if (!Database.isAvailable()) return List.copyOf(demoDelays);
        List<DelayAlert> out=new ArrayList<>(); query("SELECT * FROM delay_alerts ORDER BY created_at DESC",p->{},r->out.add(new DelayAlert(r.getLong("shipment_id"),r.getInt("checkpoint_no"),r.getString("message"),r.getTimestamp("created_at").toLocalDateTime(),r.getTimestamp("revised_eta").toLocalDateTime())));return out;
    }
    private interface Binder { void bind(PreparedStatement p)throws SQLException; }
    private interface Row { void read(ResultSet r)throws SQLException; }
    private void update(String sql,Binder b){updateCount(sql,b);}
    private int updateCount(String sql,Binder b){try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){b.bind(p);return p.executeUpdate();}catch(SQLException e){throw new IllegalStateException("Delivery record persistence failed: "+e.getMessage(),e);}}
    private void query(String sql,Binder b,Row row){try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){b.bind(p);try(ResultSet r=p.executeQuery()){while(r.next())row.read(r);}}catch(SQLException e){throw new IllegalStateException("Delivery record query failed: "+e.getMessage(),e);}}
}
