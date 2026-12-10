package org.example.twopctransaction;

public interface TwoPhaseCommit {

    boolean prepare() throws Exception;
    void commit() throws Exception;
    void rollback() throws Exception;
    ParticipantState getState();

}
