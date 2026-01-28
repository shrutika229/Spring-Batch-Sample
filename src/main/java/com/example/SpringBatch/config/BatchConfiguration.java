//package com.example.SpringBatch.config;
//
//import com.example.SpringBatch.decider.MyJobExecutionDecider;
//import com.example.SpringBatch.listner.MyStepExecutionListner;
//import org.springframework.batch.core.Job;
//import org.springframework.batch.core.Step;
//import org.springframework.batch.core.StepContribution;
//import org.springframework.batch.core.StepExecutionListener;
//import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
//import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
//import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
//import org.springframework.batch.core.job.flow.JobExecutionDecider;
//import org.springframework.batch.core.scope.context.ChunkContext;
//import org.springframework.batch.core.step.tasklet.Tasklet;
//import org.springframework.batch.repeat.RepeatStatus;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//@EnableBatchProcessing
//public class BatchConfiguration {
//
//    @Autowired
//    public JobBuilderFactory jobBuilderFactory;
//
//    @Autowired
//    public StepBuilderFactory stepBuilderFactory;
//
//    @Bean
//    public StepExecutionListener myStepExecutionListener(){
//        return new MyStepExecutionListner();
//    }
//
//    @Bean
//    public JobExecutionDecider myJobExecutionDecider(){
//        return new MyJobExecutionDecider();
//    }
//
//    @Bean
//    public Step Step1() {
//        return this.stepBuilderFactory.get("Step1")
//                .tasklet(new Tasklet() {
//                    @Override
//                    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
//                        System.out.println("First step executed !!");
//                        return RepeatStatus.FINISHED; // methods execued only once
//                    }
//                }).build();
//    }
//
//    @Bean
//    public Step Step2() {
//        return this.stepBuilderFactory.get("Step2")
//                .tasklet(new Tasklet() {
//                    @Override
//                    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
//                        System.out.println("Second step executed !!");
//                        boolean isSuccess = false;
//                        if(isSuccess){
//                            throw new RuntimeException("Failing the step to demonstrate step execution order");
//                        }
//                        return RepeatStatus.FINISHED; // methods execued only once
//                    }
//                })
//                //.listener(myStepExecutionListener())
//                .build();
//    }
//
//    @Bean
//    public Step Step3() {
//        return this.stepBuilderFactory.get("Step3")
//                .tasklet(new Tasklet() {
//                    @Override
//                    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
//                        System.out.println("Third step executed !!");
//                        return RepeatStatus.FINISHED; // methods execued only once
//                    }
//                }).build();
//    }
//
//    @Bean
//    public Step Step4() {
//        return this.stepBuilderFactory.get("Step4")
//                .tasklet(new Tasklet() {
//                    @Override
//                    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
//                        System.out.println("four step executed !!");
//                        return RepeatStatus.FINISHED; // methods execued only once
//                    }
//                }).build();
//    }
//
//    @Bean
//    public Job firstJob() {
//        return this.jobBuilderFactory.get("firstJob")
//                //.preventRestart()// always start a new job instance
//                .start(Step1())
////                .next(Step2())
////                .next(Step3())
////                .on("COMPLETED").to(Step2())
////                .from(Step2()).on("TEST_STATUS").to(Step3())
////                .from(Step2()).on("*").to(Step4())
//                .on("COMPLETED").to(myJobExecutionDecider())
//                .on("TEST_STATUS").to(Step2())
//                .from(myJobExecutionDecider()).on("*").to(Step3())
//                .end()
//                .build();
//    }
//}
